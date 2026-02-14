import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;
import java.io.*;
import java.util.*;

/**
 * Code generator that parses draw.io XML files and generates Java classes.
 *
 * Translation rules:
 *   Rectangle          -> Java class
 *   Arrow (block head) -> Inheritance (extends)
 *   Arrow (open head)  -> Association (field reference)
 *   Label "name (1)"   -> Single reference field
 *   Label "name (N)"   -> List reference field
 */
public class CodeGenerator {

    // Parsed model elements
    private final Map<String, String> classes = new LinkedHashMap<>();       // id -> name
    private final List<Inheritance> inheritances = new ArrayList<>();
    private final List<Association> associations = new ArrayList<>();

    // Simple data holders for parsed relationships
    static class Inheritance {
        String childId;
        String parentId;

        Inheritance(String childId, String parentId) {
            this.childId = childId;
            this.parentId = parentId;
        }
    }

    static class Association {
        String sourceId;
        String targetId;
        String name;
        String cardinality; // "1" or "N"

        Association(String sourceId, String targetId, String name, String cardinality) {
            this.sourceId = sourceId;
            this.targetId = targetId;
            this.name = name;
            this.cardinality = cardinality;
        }
    }

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java CodeGenerator <input.drawio> <output-directory>");
            System.exit(1);
        }

        String inputFile = args[0];
        String outputDir = args[1];

        CodeGenerator generator = new CodeGenerator();
        generator.parse(inputFile);
        generator.generate(outputDir);
    }

    /**
     * ALGORITHM - Parse Phase:
     * 1. Load the draw.io XML file
     * 2. Find all mxCell elements
     * 3. For each mxCell:
     *    a. If it has a "value" and style contains "rounded=0" or "whiteSpace=wrap"
     *       and it is a vertex -> it is a class (Rectangle)
     *    b. If it is an edge with style "endArrow=block;endFill=0" -> it is inheritance
     *    c. If it is an edge with style "endArrow=open" and has a value -> it is an association
     * 4. For associations, parse the label to extract name and cardinality
     */
    public void parse(String inputFile) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new File(inputFile));
            doc.getDocumentElement().normalize();

            NodeList cellNodes = doc.getElementsByTagName("mxCell");

            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cell = (Element) cellNodes.item(i);
                String id = cell.getAttribute("id");
                String value = cell.getAttribute("value");
                String style = cell.getAttribute("style");
                String vertex = cell.getAttribute("vertex");
                String edge = cell.getAttribute("edge");
                String source = cell.getAttribute("source");
                String target = cell.getAttribute("target");

                // Step 3a: Identify classes (rectangles/vertices with a value)
                if ("1".equals(vertex) && value != null && !value.isEmpty() && style != null && style.contains("whiteSpace=wrap")) {
                    classes.put(id, value.trim());
                }

                // Step 3b: Identify inheritance (edge with block arrow, no fill)
                if ("1".equals(edge) && style != null && style.contains("endArrow=block") && style.contains("endFill=0")) {
                    inheritances.add(new Inheritance(source, target));
                }

                // Step 3c: Identify associations (edge with open arrow and a label)
                if ("1".equals(edge) && style != null && style.contains("endArrow=open") && value != null && !value.isEmpty()) {
                    String[] parsed = parseLabel(value.trim());
                    associations.add(new Association(source, target, parsed[0], parsed[1]));
                }
            }

            System.out.println("Parsed " + classes.size() + " classes, "
                + inheritances.size() + " inheritance relationships, "
                + associations.size() + " associations.");

        } catch (Exception e) {
            System.err.println("Error parsing input file: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    /**
     * Parse a label like "drives (1)" or "has (N)" into [name, cardinality].
     */
    private String[] parseLabel(String label) {
        String name = label;
        String cardinality = "1";

        // Match pattern: "name (cardinality)"
        int parenStart = label.lastIndexOf('(');
        int parenEnd = label.lastIndexOf(')');
        if (parenStart != -1 && parenEnd != -1 && parenEnd > parenStart) {
            name = label.substring(0, parenStart).trim();
            cardinality = label.substring(parenStart + 1, parenEnd).trim();
        }

        return new String[]{name, cardinality};
    }

    /**
     * ALGORITHM - Generate Phase:
     * For each class in the model:
     * 1. Create a Java file named after the class
     * 2. If the class has an inheritance relationship, add "extends ParentClass"
     * 3. For each association where this class is the source:
     *    a. If cardinality is "1" -> generate a private field of the target type
     *    b. If cardinality is "N" -> generate a private List<TargetType> field
     * 4. Generate a constructor
     * 5. Generate getter and setter methods for each field
     */
    public void generate(String outputDir) {
        File dir = new File(outputDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        for (Map.Entry<String, String> entry : classes.entrySet()) {
            String classId = entry.getKey();
            String className = entry.getValue();
            String code = generateClass(classId, className);

            String fileName = className.replace(" ", "") + ".java";
            File outputFile = new File(dir, fileName);
            try (PrintWriter writer = new PrintWriter(outputFile)) {
                writer.print(code);
                System.out.println("Generated: " + outputFile.getPath());
            } catch (FileNotFoundException e) {
                System.err.println("Error writing file: " + e.getMessage());
            }
        }
    }

    private String generateClass(String classId, String className) {
        StringBuilder sb = new StringBuilder();
        String safeClassName = className.replace(" ", "");

        // Check if we need List import
        boolean needsList = false;
        for (Association assoc : associations) {
            if (assoc.sourceId.equals(classId) && "N".equalsIgnoreCase(assoc.cardinality)) {
                needsList = true;
                break;
            }
        }

        // Imports
        if (needsList) {
            sb.append("import java.util.ArrayList;\n");
            sb.append("import java.util.List;\n\n");
        }

        // Class declaration
        String parentClass = findParent(classId);
        sb.append("public class ").append(safeClassName);
        if (parentClass != null) {
            sb.append(" extends ").append(parentClass.replace(" ", ""));
        }
        sb.append(" {\n\n");

        // Collect fields for this class
        List<String[]> fields = new ArrayList<>(); // [type, name, cardinality]
        for (Association assoc : associations) {
            if (assoc.sourceId.equals(classId)) {
                String targetName = classes.get(assoc.targetId);
                if (targetName != null) {
                    String safeTarget = targetName.replace(" ", "");
                    fields.add(new String[]{safeTarget, assoc.name, assoc.cardinality});
                }
            }
        }

        // Generate fields
        for (String[] field : fields) {
            String type = field[0];
            String name = field[1];
            String card = field[2];

            if ("N".equalsIgnoreCase(card)) {
                sb.append("    private List<").append(type).append("> ").append(name)
                  .append(" = new ArrayList<>();\n");
            } else {
                sb.append("    private ").append(type).append(" ").append(name).append(";\n");
            }
        }

        if (!fields.isEmpty()) {
            sb.append("\n");
        }

        // Default constructor
        sb.append("    public ").append(safeClassName).append("() {\n");
        if (parentClass != null) {
            sb.append("        super();\n");
        }
        sb.append("    }\n\n");

        // Getters and setters
        for (String[] field : fields) {
            String type = field[0];
            String name = field[1];
            String card = field[2];
            String capitalizedName = name.substring(0, 1).toUpperCase() + name.substring(1);

            if ("N".equalsIgnoreCase(card)) {
                // Getter for list
                sb.append("    public List<").append(type).append("> get").append(capitalizedName)
                  .append("() {\n");
                sb.append("        return this.").append(name).append(";\n");
                sb.append("    }\n\n");

                // Add method
                sb.append("    public void add").append(capitalizedName.endsWith("s") ? capitalizedName : capitalizedName)
                  .append("(").append(type).append(" item) {\n");
                sb.append("        this.").append(name).append(".add(item);\n");
                sb.append("    }\n\n");

                // Remove method
                sb.append("    public void remove").append(capitalizedName)
                  .append("(").append(type).append(" item) {\n");
                sb.append("        this.").append(name).append(".remove(item);\n");
                sb.append("    }\n\n");
            } else {
                // Getter
                sb.append("    public ").append(type).append(" get").append(capitalizedName)
                  .append("() {\n");
                sb.append("        return this.").append(name).append(";\n");
                sb.append("    }\n\n");

                // Setter
                sb.append("    public void set").append(capitalizedName)
                  .append("(").append(type).append(" ").append(name).append(") {\n");
                sb.append("        this.").append(name).append(" = ").append(name).append(";\n");
                sb.append("    }\n\n");
            }
        }

        sb.append("}\n");
        return sb.toString();
    }

    /**
     * Find the parent class name for a given class ID (via inheritance relationships).
     */
    private String findParent(String classId) {
        for (Inheritance inh : inheritances) {
            if (inh.childId.equals(classId)) {
                return classes.get(inh.parentId);
            }
        }
        return null;
    }
}
