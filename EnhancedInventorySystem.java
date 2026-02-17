
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * EnhancedInventorySystem.java - UI with Sidebar & Advanced Scanning Features:
 * Dashboard, sortable tables, search filters, dedicated Scan Center.
 * Compile/run: javac EnhancedInventorySystem.java
 */
// Data classes
class Product {

    protected int id;
    private String name;
    @SuppressWarnings("FieldMayBeFinal")
    private String description;
    @SuppressWarnings("FieldMayBeFinal")
    private String category;
    private int quantity;
    private double price;
    @SuppressWarnings("FieldMayBeFinal")
    private int lowStockThreshold;
    private int supplierId;
    private String barcode;

    public Product(String name, String desc, String cat, int qty, double price, int thresh, int supplierId, String barcode) {
        this.id = 0;
        this.name = name;
        this.description = desc;
        this.category = cat;
        this.quantity = qty;
        this.price = price;
        this.lowStockThreshold = thresh;
        this.supplierId = supplierId;
        this.barcode = (barcode == null) ? "" : barcode;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public int getLowStockThreshold() {
        return lowStockThreshold;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setQuantity(int qty) {
        this.quantity = qty;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public boolean isLowStock() {
        return quantity < lowStockThreshold;
    }

    @Override
    public String toString() {
        return String.format("ID:%d | %s | Cat:%s | Qty:%d | Price:%.2f | Barcode:%s", id, name, category, quantity, price, barcode);
    }
}

class Order {

    protected int id;
    @SuppressWarnings("FieldMayBeFinal")
    private String customer;
    @SuppressWarnings("FieldMayBeFinal")
    private int priority;
    private Map<Integer, Integer> items;
    private String status;

    public Order(String cust, int prio, Map<Integer, Integer> items) {
        this.id = 0;
        this.customer = cust;
        this.priority = prio;
        this.items = new HashMap<>(items != null ? items : new HashMap<>());
        this.status = "Pending";
    }

    public int getId() {
        return id;
    }

    public String getCustomer() {
        return customer;
    }

    public int getPriority() {
        return priority;
    }

    public Map<Integer, Integer> getItems() {
        return items;
    }

    public String getStatus() {
        return status;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setStatus(String s) {
        this.status = s;
    }

    public void setItems(Map<Integer, Integer> items) {
        this.items = items;
    }
}

class Supplier {

    protected int id;
    private String name;
    private String phone;

    public Supplier(String name, String phone) {
        this.id = 0;
        this.name = name;
        this.phone = phone;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}

class Kit {

    protected int id;
    @SuppressWarnings("FieldMayBeFinal")
    private String name;
    private Map<Integer, Integer> components;
    @SuppressWarnings("FieldMayBeFinal")
    private int outputProductId;
    @SuppressWarnings("FieldMayBeFinal")
    private int outputQtyPerKit;

    public Kit(String name, Map<Integer, Integer> components, int outputProductId, int outputQtyPerKit) {
        this.id = 0;
        this.name = name;
        this.components = new HashMap<>(components != null ? components : new HashMap<>());
        this.outputProductId = outputProductId;
        this.outputQtyPerKit = outputQtyPerKit;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Map<Integer, Integer> getComponents() {
        return components;
    }

    public int getOutputProductId() {
        return outputProductId;
    }

    public int getOutputQtyPerKit() {
        return outputQtyPerKit;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setComponents(Map<Integer, Integer> components) {
        this.components = components;
    }
}

class BillOfMaterials {

    protected int id;
    @SuppressWarnings("FieldMayBeFinal")
    private int finishedProductId;
    private Map<Integer, Integer> componentsPerUnit;

    public BillOfMaterials(int finishedProductId, Map<Integer, Integer> componentsPerUnit) {
        this.id = 0;
        this.finishedProductId = finishedProductId;
        this.componentsPerUnit = new HashMap<>(componentsPerUnit != null ? componentsPerUnit : new HashMap<>());
    }

    public int getId() {
        return id;
    }

    public int getFinishedProductId() {
        return finishedProductId;
    }

    public Map<Integer, Integer> getComponentsPerUnit() {
        return componentsPerUnit;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setComponentsPerUnit(Map<Integer, Integer> components) {
        this.componentsPerUnit = components;
    }
}

class WorkOrder {

    protected int id;
    @SuppressWarnings("FieldMayBeFinal")
    private int finishedProductId;
    @SuppressWarnings("FieldMayBeFinal")
    private int quantity;
    private String status;
    @SuppressWarnings("FieldMayBeFinal")
    private List<String> stepsLog = new ArrayList<>();

    public WorkOrder(int finishedProductId, int quantity) {
        this.id = 0;
        this.finishedProductId = finishedProductId;
        this.quantity = quantity;
        this.status = "Pending";
    }

    public int getId() {
        return id;
    }

    public int getFinishedProductId() {
        return finishedProductId;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getStatus() {
        return status;
    }

    public List<String> getStepsLog() {
        return stepsLog;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setStatus(String s) {
        this.status = s;
    }

    public void addLog(String s) {
        stepsLog.add(s);
    }
}

// InventoryManager
class InventoryManager {

    private static final String PRODUCTS_FILE = "products.csv";
    private static final String SUPPLIERS_FILE = "suppliers.csv";
    private static final String ORDERS_FILE = "orders.csv";
    private static final String KITS_FILE = "kits.csv";
    private static final String BOM_FILE = "boms.csv";
    private static final String WORK_ORDERS_FILE = "work_orders.csv";
    private static final String WORK_LOGS_FILE = "work_orders_log.csv";
    private static final String SCAN_LOG_FILE = "scan_history.csv";
    @SuppressWarnings("FieldMayBeFinal")
    private Map<Integer, Product> products = new HashMap<>();
    @SuppressWarnings("FieldMayBeFinal")
    private Map<Integer, Order> orders = new HashMap<>();
    @SuppressWarnings("FieldMayBeFinal")
    private Map<Integer, Supplier> suppliers = new HashMap<>();
    @SuppressWarnings("FieldMayBeFinal")
    private Map<Integer, Kit> kits = new HashMap<>();
    @SuppressWarnings("FieldMayBeFinal")
    private Map<Integer, BillOfMaterials> boms = new HashMap<>();
    @SuppressWarnings("FieldMayBeFinal")
    private Map<Integer, WorkOrder> workOrders = new HashMap<>();

    private int productCounter = 1, orderCounter = 1, supplierCounter = 1, kitCounter = 1, bomCounter = 1, workOrderCounter = 1;

    @SuppressWarnings("OverridableMethodCallInConstructor")
    public InventoryManager() {
        loadAllData();
    }

    // CSV helpers
// Updated CSV helpers (add to InventoryManager)
    private void saveToCSV(String filename, List<String[]> rows, String[] headers) {
        // Auto-backup
        File backup = new File(filename + ".backup");
        File original = new File(filename);
        if (original.exists()) {
            try {
                // Simple copy for backup (using Files.copy in Java 7+)
                java.nio.file.Files.copy(original.toPath(), backup.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                System.out.println("Backup created: " + backup.getName());  // Console log
            } catch (IOException e) {
                System.err.println("Warning: Could not create backup for " + filename + ": " + e.getMessage());
            }
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println(String.join(",", headers));
            for (String[] row : rows) {
                String[] escaped = new String[row.length];
                for (int i = 0; i < row.length; i++) {
                    escaped[i] = escapeCSVValue(row[i]);
                }
                writer.println(String.join(",", escaped));
            }
            writer.flush();  // Ensure immediate write to disk
            System.out.println("Saved " + rows.size() + " rows to " + filename);  // Success log
        } catch (IOException e) {
            System.err.println("Error saving " + filename + ": " + e.getMessage());
        }
    }

    private List<String[]> loadFromCSV(String filename, String[] headers) {
        List<String[]> rows = new ArrayList<>();
        File file = new File(filename);
        if (!file.exists()) {
            System.out.println("No file found: " + filename + " (starting empty)");
            return rows;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean skipHeader = true;
            int rowCount = 0;
            int skippedCount = 0;
            while ((line = reader.readLine()) != null) {
                if (skipHeader) {
                    skipHeader = false;
                    continue;
                }
                String[] fields = parseCSVLine(line);
                // More forgiving: Require at least core fields, pad if short, truncate if long
                if (fields.length >= 4) {  // At least id,customer,priority,status (items optional)
                    String[] padded = new String[headers.length];
                    System.arraycopy(fields, 0, padded, 0, Math.min(fields.length, headers.length));
                    if (fields.length < headers.length) {
                        for (int i = fields.length; i < headers.length; i++) {
                            padded[i] = "";  // Pad missing with empty
                        }
                    }
                    rows.add(padded);
                    rowCount++;
                    System.out.println("Loaded row " + rowCount + " from " + filename + ": " + Arrays.toString(padded));  // Debug each row
                } else {
                    skippedCount++;
                    System.out.println("Skipped short row (" + fields.length + " fields) in " + filename + ": " + line);
                }
            }
            System.out.println("Loaded " + rowCount + " rows from " + filename + " (skipped " + skippedCount + ")");
        } catch (IOException e) {
            System.err.println("Error loading " + filename + ": " + e.getMessage());
        }
        return rows;
    }

    private String escapeCSVValue(String value) {
        if (value == null) {
            return "";
        }
        value = value.replace("\"", "\"\"");
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            value = "\"" + value + "\"";
        }
        return value;
    }

    @SuppressWarnings("CollectionsToArray")
    private String[] parseCSVLine(String line) {
        List<String> fields = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder field = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                fields.add(field.toString().replace("\"\"", "\""));
                field = new StringBuilder();
            } else {
                field.append(c);
            }
        }
        fields.add(field.toString().replace("\"\"", "\""));
        return fields.toArray(new String[0]);
    }

    private Map<Integer, Integer> parseMap(String mapStr) {
        Map<Integer, Integer> map = new HashMap<>();
        if (mapStr == null || mapStr.isEmpty()) {
            return map;
        }
        for (String pair : mapStr.split(";")) {
            if (pair.contains(":")) {
                String[] kv = pair.split(":", 2);
                try {
                    map.put(Integer.valueOf(kv[0].trim()), Integer.valueOf(kv[1].trim()));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return map;
    }

    private String serializeMap(Map<Integer, Integer> map) {
        if (map == null || map.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            if (sb.length() > 0) {
                sb.append(";");
            }
            sb.append(entry.getKey()).append(":").append(entry.getValue());
        }
        return sb.toString();
    }

    private void saveLogEntry(int woId, String log) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        File file = new File(WORK_LOGS_FILE);
        boolean exists = file.exists();
        try (PrintWriter writer = new PrintWriter(new FileWriter(file, true))) {
            if (!exists) {
                writer.println("wo_id,timestamp,log_entry");
            }
            writer.println(String.valueOf(woId) + "," + timestamp + "," + escapeCSVValue(log));
        } catch (IOException e) {
            System.err.println("Error saving log: " + e.getMessage());
        }
    }

    private List<String> loadLogsForWO(int woId) {
        List<String> logs = new ArrayList<>();
        List<String[]> rows = loadFromCSV(WORK_LOGS_FILE, new String[]{"wo_id", "timestamp", "log_entry"});
        for (String[] row : rows) {
            if (row.length > 0) {
                try {
                    if (Integer.parseInt(row[0]) == woId) {
                        logs.add(row[2]);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return logs;
    }

    private void saveScanHistory(String barcode, String action, String result) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        File file = new File(SCAN_LOG_FILE);
        boolean exists = file.exists();
        try (PrintWriter writer = new PrintWriter(new FileWriter(file, true))) {
            if (!exists) {
                writer.println("timestamp,barcode,action,result");
            }
            writer.println(timestamp + "," + escapeCSVValue(barcode) + "," + escapeCSVValue(action) + "," + escapeCSVValue(result));
        } catch (IOException e) {
            System.err.println("Error saving scan history: " + e.getMessage());
        }
    }

    // Load methods
    void loadAllData() {
        loadProducts();
        loadSuppliers();
        loadOrders();
        loadKits();
        loadBOMs();
        loadWorkOrders();
    }

    private void loadProducts() {
        products.clear();
        String[] headers = {"id", "name", "description", "category", "quantity", "price", "low_stock_threshold", "supplier_id", "barcode"};
        List<String[]> rows = loadFromCSV(PRODUCTS_FILE, headers);
        for (String[] row : rows) {
            try {
                if (row.length >= 9) {
                    int id = Integer.parseInt(row[0]);
                    Product p = new Product(row[1], row[2], row[3], Integer.parseInt(row[4]), Double.parseDouble(row[5]), Integer.parseInt(row[6]), Integer.parseInt(row[7]), row[8]);
                    p.setId(id);
                    products.put(id, p);
                    productCounter = Math.max(productCounter, id + 1);
                }
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                System.err.println("Error loading product: " + e.getMessage());
            }
        }
    }

    private void loadSuppliers() {
        suppliers.clear();
        String[] headers = {"id", "name", "phone"};
        List<String[]> rows = loadFromCSV(SUPPLIERS_FILE, headers);
        for (String[] row : rows) {
            try {
                if (row.length >= 3) {
                    int id = Integer.parseInt(row[0]);
                    Supplier s = new Supplier(row[1], row[2]);
                    s.setId(id);
                    suppliers.put(id, s);
                    supplierCounter = Math.max(supplierCounter, id + 1);
                }
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                System.err.println("Error loading supplier: " + e.getMessage());
            }
        }
    }

    private void loadOrders() {
        orders.clear();
        String[] headers = {"id", "customer", "priority", "status", "items"};
        List<String[]> rows = loadFromCSV(ORDERS_FILE, headers);
        int loadedCount = 0;
        for (String[] row : rows) {
            try {
                int id = Integer.parseInt(row[0].trim());  // ID always required
                String customer = row[1] != null ? row[1].trim() : "Unknown";
                int priority = row.length > 2 && !row[2].trim().isEmpty() ? Integer.parseInt(row[2].trim()) : 2;  // Default to 2 if missing
                String status = row.length > 3 && !row[3].trim().isEmpty() ? row[3].trim() : "Pending";  // Default status
                Map<Integer, Integer> items = row.length > 4 && !row[4].trim().isEmpty() ? parseMap(row[4]) : new HashMap<>();  // Empty if missing
                Order o = new Order(customer, priority, items);
                o.setStatus(status);
                o.setId(id);
                orders.put(id, o);
                orderCounter = Math.max(orderCounter, id + 1);
                loadedCount++;
            } catch (NumberFormatException e) {
                System.err.println("Parse error in orders.csv row: " + Arrays.toString(row) + " - " + e.getMessage() + " (skipping)");
            } catch (Exception e) {
                System.err.println("Unexpected error loading order row: " + Arrays.toString(row) + " - " + e.getMessage());
            }
        }
        System.out.println("Orders loaded successfully: " + loadedCount + " | Total in memory: " + orders.size());
        if (loadedCount == 0 && !rows.isEmpty()) {
            System.out.println("Warning: Rows present but none loaded—check CSV format.");
        }
    }

    private void loadKits() {
        kits.clear();
        String[] headers = {"id", "name", "components", "output_product_id", "output_qty_per_kit"};
        List<String[]> rows = loadFromCSV(KITS_FILE, headers);
        for (String[] row : rows) {
            try {
                if (row.length >= 5) {
                    int id = Integer.parseInt(row[0]);
                    Map<Integer, Integer> comps = parseMap(row[2]);
                    Kit k = new Kit(row[1], comps, Integer.parseInt(row[3]), Integer.parseInt(row[4]));
                    k.setId(id);
                    kits.put(id, k);
                    kitCounter = Math.max(kitCounter, id + 1);
                }
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                System.err.println("Error loading kit: " + e.getMessage());
            }
        }
    }

    private void loadBOMs() {
        boms.clear();
        String[] headers = {"id", "finished_product_id", "components"};
        List<String[]> rows = loadFromCSV(BOM_FILE, headers);
        for (String[] row : rows) {
            try {
                if (row.length >= 3) {
                    int id = Integer.parseInt(row[0]);
                    Map<Integer, Integer> comps = parseMap(row[2]);
                    BillOfMaterials bom = new BillOfMaterials(Integer.parseInt(row[1]), comps);
                    bom.setId(id);
                    boms.put(id, bom);
                    bomCounter = Math.max(bomCounter, id + 1);
                }
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                System.err.println("Error loading BOM: " + e.getMessage());
            }
        }
    }

    private void loadWorkOrders() {
        workOrders.clear();
        String[] headers = {"id", "finished_product_id", "quantity", "status"};
        List<String[]> rows = loadFromCSV(WORK_ORDERS_FILE, headers);
        for (String[] row : rows) {
            try {
                if (row.length >= 4) {
                    int id = Integer.parseInt(row[0]);
                    WorkOrder wo = new WorkOrder(Integer.parseInt(row[1]), Integer.parseInt(row[2]));
                    wo.setId(id);
                    wo.setStatus(row[3]);
                    wo.getStepsLog().addAll(loadLogsForWO(id));
                    workOrders.put(id, wo);
                    workOrderCounter = Math.max(workOrderCounter, id + 1);
                }
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                System.err.println("Error loading work order: " + e.getMessage());
            }
        }
    }

    // Save methods
    private void saveAll() {
        saveProducts();
        saveSuppliers();
        saveOrders();
        saveKits();
        saveBOMs();
        saveWorkOrders();
    }

    private void saveProducts() {
        List<String[]> rows = new ArrayList<>();
        String[] headers = {"id", "name", "description", "category", "quantity", "price", "low_stock_threshold", "supplier_id", "barcode"};
        for (Product p : products.values()) {
            rows.add(new String[]{
                String.valueOf(p.getId()), p.getName(), p.getDescription(), p.getCategory(),
                String.valueOf(p.getQuantity()), String.valueOf(p.getPrice()),
                String.valueOf(p.getLowStockThreshold()), String.valueOf(p.getSupplierId()), p.getBarcode()
            });
        }
        saveToCSV(PRODUCTS_FILE, rows, headers);
    }

    private void saveSuppliers() {
        List<String[]> rows = new ArrayList<>();
        String[] headers = {"id", "name", "phone"};
        for (Supplier s : suppliers.values()) {
            rows.add(new String[]{String.valueOf(s.getId()), s.getName(), s.getPhone()});
        }
        saveToCSV(SUPPLIERS_FILE, rows, headers);
    }

    private void saveOrders() {
        List<String[]> rows = new ArrayList<>();
        String[] headers = {"id", "customer", "priority", "status", "items"};
        for (Order o : orders.values()) {
            rows.add(new String[]{
                String.valueOf(o.getId()), o.getCustomer(), String.valueOf(o.getPriority()),
                o.getStatus(), serializeMap(o.getItems())
            });
        }
        saveToCSV(ORDERS_FILE, rows, headers);  // Now logs and backups
    }

    private void saveKits() {
        List<String[]> rows = new ArrayList<>();
        String[] headers = {"id", "name", "components", "output_product_id", "output_qty_per_kit"};
        for (Kit k : kits.values()) {
            rows.add(new String[]{
                String.valueOf(k.getId()), k.getName(), serializeMap(k.getComponents()),
                String.valueOf(k.getOutputProductId()), String.valueOf(k.getOutputQtyPerKit())
            });
        }
        saveToCSV(KITS_FILE, rows, headers);
    }

    private void saveBOMs() {
        List<String[]> rows = new ArrayList<>();
        String[] headers = {"id", "finished_product_id", "components"};
        for (BillOfMaterials bom : boms.values()) {
            rows.add(new String[]{
                String.valueOf(bom.getId()), String.valueOf(bom.getFinishedProductId()),
                serializeMap(bom.getComponentsPerUnit())
            });
        }
        saveToCSV(BOM_FILE, rows, headers);
    }

    private void saveWorkOrders() {
        List<String[]> rows = new ArrayList<>();
        String[] headers = {"id", "finished_product_id", "quantity", "status"};
        for (WorkOrder wo : workOrders.values()) {
            rows.add(new String[]{
                String.valueOf(wo.getId()), String.valueOf(wo.getFinishedProductId()),
                String.valueOf(wo.getQuantity()), wo.getStatus()
            });
        }
        saveToCSV(WORK_ORDERS_FILE, rows, headers);
    }

    // Getters
    public List<Product> getProducts() {
        return new ArrayList<>(products.values());
    }

    public List<Order> getOrders() {
        return new ArrayList<>(orders.values());
    }

    public List<Supplier> getSuppliers() {
        return new ArrayList<>(suppliers.values());
    }

    public List<Kit> getKits() {
        return new ArrayList<>(kits.values());
    }

    public List<BillOfMaterials> getBOMs() {
        return new ArrayList<>(boms.values());
    }

    public List<WorkOrder> getWorkOrders() {
        return new ArrayList<>(workOrders.values());
    }

    // Product Operations
    public void addProduct(String name, String desc, String cat, int qty, double price, int thresh, int supId, String barcode) {
        Product p = new Product(name, desc, cat, qty, price, thresh, supId, barcode);
        p.setId(productCounter++);
        products.put(p.getId(), p);
        saveAll();
    }

    public void editProduct(int id, String newName, int newQty, double newPrice, String newBarcode) {
        Product p = findProductById(id);
        if (p != null) {
            p.setName(newName);
            p.setQuantity(newQty);
            p.setPrice(newPrice);
            p.setBarcode(newBarcode);
            saveAll();
        }
    }

    public void removeProduct(int id) {
        products.remove(id);
        saveAll();
    }

    public Product findProductById(int id) {
        return products.get(id);
    }

    public Product findProductByBarcode(String barcode) {
        if (barcode == null || barcode.trim().isEmpty()) {
            return null;
        }
        barcode = barcode.trim();
        for (Product p : products.values()) {
            if (barcode.equals(p.getBarcode()) || barcode.equals(String.valueOf(p.getId()))) {
                return p;
            }
        }
        return null;
    }

    public List<Product> searchProducts(String query) {
        List<Product> res = new ArrayList<>();
        if (query == null || query.isEmpty()) {
            return getProducts();
        }
        query = query.toLowerCase();
        for (Product p : products.values()) {
            if (p.getName().toLowerCase().contains(query) || p.getCategory().toLowerCase().contains(query) || p.getBarcode().toLowerCase().contains(query)) {
                res.add(p);
            }
        }
        return res;
    }

    public String adjustStockOnScan(String barcode, int delta) {
        Product p = findProductByBarcode(barcode);
        if (p == null) {
            return "Product not found for barcode/ID: " + barcode;
        }
        int oldQty = p.getQuantity();
        p.setQuantity(oldQty + delta);
        saveAll();
        String action = delta > 0 ? "Added " + delta : "Removed " + Math.abs(delta);
        saveScanHistory(barcode, action + " stock", p.toString() + " (New Qty: " + p.getQuantity() + ")");
        return action + ": " + p.getName() + " (Qty: " + oldQty + " -> " + p.getQuantity() + ")";
    }

    // Other operations
    public void acceptOrder(String customer, int priority, Map<Integer, Integer> items) {
        Order o = new Order(customer, priority, items);
        o.setId(orderCounter++);
        orders.put(o.getId(), o);
        saveAll();
        System.out.println("Order added and saved: ID " + o.getId());  // Log
    }

    public void processOrders() {
        for (Order o : new ArrayList<>(orders.values())) {
            if (!"Pending".equals(o.getStatus())) {
                continue;
            }
            boolean canFulfill = true;
            for (Map.Entry<Integer, Integer> e : o.getItems().entrySet()) {
                Product p = findProductById(e.getKey());
                if (p == null || p.getQuantity() < e.getValue()) {
                    canFulfill = false;
                    break;
                }
            }
            if (canFulfill) {
                for (Map.Entry<Integer, Integer> e : o.getItems().entrySet()) {
                    Product p = findProductById(e.getKey());
                    if (p != null) {
                        p.setQuantity(p.getQuantity() - e.getValue());
                    }
                }
                o.setStatus("Fulfilled");
            } else {
                o.setStatus("Backordered");
            }
        }
        saveAll();
        System.out.println("Orders processed and saved: " + orders.size() + " total");
    }

    public void cancelOrder(int id) {
        Order o = orders.get(id);
        if (o != null) {
            o.setStatus("Cancelled");
            saveAll();
            System.out.println("Order cancelled and saved: ID " + id);
        }
    }

    public void addSupplier(String name, String phone) {
        Supplier s = new Supplier(name, phone);
        s.setId(supplierCounter++);
        suppliers.put(s.getId(), s);
        saveAll();
    }

    public Kit createKit(String name, Map<Integer, Integer> components, int outputProductId, int outputQtyPerKit) {
        Kit kit = new Kit(name, components, outputProductId, outputQtyPerKit);
        kit.setId(kitCounter++);
        kits.put(kit.getId(), kit);
        saveAll();
        return kit;
    }

    public String assembleKit(int kitId, int count) {
        Kit kit = kits.get(kitId);
        if (kit == null) {
            return "Kit not found.";
        }
        for (Map.Entry<Integer, Integer> comp : kit.getComponents().entrySet()) {
            Product p = findProductById(comp.getKey());
            if (p == null) {
                return "Component product ID " + comp.getKey() + " not found.";
            }
            long needed = (long) comp.getValue() * count;
            if (p.getQuantity() < needed) {
                return "Insufficient stock for " + p.getName() + " (need " + needed + ", have " + p.getQuantity() + ").";
            }
        }
        for (Map.Entry<Integer, Integer> comp : kit.getComponents().entrySet()) {
            Product p = findProductById(comp.getKey());
            int needed = comp.getValue() * count;
            p.setQuantity(p.getQuantity() - needed);
        }
        if (kit.getOutputProductId() > 0) {
            Product out = findProductById(kit.getOutputProductId());
            if (out != null) {
                out.setQuantity(out.getQuantity() + kit.getOutputQtyPerKit() * count);
            }
        }
        saveAll();
        return "Kit assembled: " + count + " x " + kit.getName();
    }

    public BillOfMaterials createBOM(int finishedProductId, Map<Integer, Integer> componentsPerUnit) {
        BillOfMaterials bom = new BillOfMaterials(finishedProductId, componentsPerUnit);
        bom.setId(bomCounter++);
        boms.put(bom.getId(), bom);
        saveAll();
        return bom;
    }

    public BillOfMaterials findBOMForProduct(int productId) {
        for (BillOfMaterials bom : boms.values()) {
            if (bom.getFinishedProductId() == productId) {
                return bom;
            }
        }
        return null;
    }

    public WorkOrder createWorkOrder(int finishedProductId, int qty) {
        WorkOrder wo = new WorkOrder(finishedProductId, qty);
        wo.setId(workOrderCounter++);
        workOrders.put(wo.getId(), wo);
        saveAll();
        return wo;
    }

    public String processWorkOrder(int workOrderId) {
        WorkOrder wo = workOrders.get(workOrderId);
        if (wo == null) {
            return "Work order not found.";
        }
        if (!"Pending".equals(wo.getStatus())) {
            return "Work order not in Pending state.";
        }
        BillOfMaterials bom = findBOMForProduct(wo.getFinishedProductId());
        if (bom == null) {
            return "No BOM found for product " + wo.getFinishedProductId();
        }
        Map<Integer, Integer> required = new HashMap<>();
        for (Map.Entry<Integer, Integer> comp : bom.getComponentsPerUnit().entrySet()) {
            long need = (long) comp.getValue() * wo.getQuantity();
            required.put(comp.getKey(), (int) need);
            Product p = findProductById(comp.getKey());
            if (p == null) {
                return "Component product " + comp.getKey() + " not found.";
            }
            if (p.getQuantity() < need) {
                return "Insufficient " + p.getName() + " (need " + need + ", have " + p.getQuantity() + ").";
            }
        }
        wo.setStatus("In Progress");
        wo.addLog("Reserved materials.");
        saveLogEntry(wo.getId(), "Reserved materials.");
        saveAll();
        for (Map.Entry<Integer, Integer> r : required.entrySet()) {
            Product p = findProductById(r.getKey());
            p.setQuantity(p.getQuantity() - r.getValue());
            String logMsg = "Consumed " + r.getValue() + " of product " + p.getName();
            wo.addLog(logMsg);
            saveLogEntry(wo.getId(), logMsg);
        }
        saveAll();
        wo.addLog("Assembly step complete.");
        saveLogEntry(wo.getId(), "Assembly step complete.");
        wo.addLog("Quality check passed.");
        saveLogEntry(wo.getId(), "Quality check passed.");
        Product finished = findProductById(wo.getFinishedProductId());
        if (finished != null) {
            finished.setQuantity(finished.getQuantity() + wo.getQuantity());
            String logMsg = "Produced " + wo.getQuantity() + " units of " + finished.getName();
            wo.addLog(logMsg);
            saveLogEntry(wo.getId(), logMsg);
        } else {
            String logMsg = "Finished product ID not found; production tallied but SKU missing.";
            wo.addLog(logMsg);
            saveLogEntry(wo.getId(), logMsg);
        }
        wo.setStatus("Completed");
        saveAll();
        return "Work order " + wo.getId() + " completed.";
    }

    public List<String> processAllWorkOrders() {
        List<String> results = new ArrayList<>();
        for (WorkOrder wo : new ArrayList<>(workOrders.values())) {
            if ("Pending".equals(wo.getStatus())) {
                results.add(processWorkOrder(wo.getId()));
            }
        }
        return results;
    }

    public String processScan(String scanText) {
        if (scanText == null || scanText.trim().isEmpty()) {
            return "Empty scan.";
        }
        scanText = scanText.trim();
        Product p = findProductByBarcode(scanText);
        if (p != null) {
            return "FOUND: " + p.toString();
        }
        return "No product matches barcode/id: " + scanText;
    }

    public void importFromCSV(String filePath) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean skipHeader = true;
            while ((line = br.readLine()) != null) {
                if (skipHeader) {
                    skipHeader = false;
                    continue;
                }
                String[] parts = parseCSVLine(line);
                if (parts.length >= 8) {
                    try {
                        addProduct(parts[0], parts[1], parts[2],
                                Integer.parseInt(parts[3]), Double.parseDouble(parts[4]),
                                Integer.parseInt(parts[5]), Integer.parseInt(parts[6]),
                                parts[7]);
                    } catch (NumberFormatException e) {
                        System.err.println("Skipping invalid row: " + line);
                    }
                }
            }
        }
    }

    public void shutdown() {
        saveAll();
    }
}

// ---------------------- GUI ----------------------
public class EnhancedInventorySystem extends JFrame {

    private InventoryManager manager;
    @SuppressWarnings("FieldMayBeFinal")
    private CardLayout cardLayout;
    @SuppressWarnings("FieldMayBeFinal")
    private JPanel contentPanel;
    @SuppressWarnings("FieldMayBeFinal")
    private JLabel statusBar;
    private JTable currentTable;
    private DefaultTableModel currentModel;
    private JTextField searchField;
    private List<Product> filteredProducts = new ArrayList<>();
    private List<Order> filteredOrders = new ArrayList<>();  // Initialize to avoid null issues
    private JTextArea historyLog;

    // Color scheme
    private static final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private static final Color SECONDARY_COLOR = new Color(44, 62, 80);
    private static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private static final Color WARNING_COLOR = Color.YELLOW;
    private static final Color DANGER_COLOR = new Color(231, 76, 60);

    public EnhancedInventorySystem() {
        manager = new InventoryManager();
        setTitle("Enhanced Inventory & Manufacturing System - Overhauled UI");
        setSize(1200, 800);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout());

        statusBar = new JLabel("Initializing...", JLabel.LEFT);
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        statusBar.setPreferredSize(new Dimension(0, 25));
        add(statusBar, BorderLayout.SOUTH);  // Add it to the frame now

        // Menu Bar
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem saveItem = new JMenuItem("Save All (Ctrl+S)");
        saveItem.addActionListener(_ -> {
            manager.shutdown();
            updateStatus("All data saved.");
        });
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(_ -> confirmExit());
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(_ -> JOptionPane.showMessageDialog(this, "Enhanced Inventory System v2.0\nOverhauled UI with Advanced Scanning\nBuilt with Swing & CSV Persistence", "About", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(aboutItem);
        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);

        // Sidebar Navigation
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBackground(SECONDARY_COLOR);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel titleLabel = new JLabel("Navigation", SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(titleLabel);
        sidebar.add(Box.createVerticalStrut(20));

        // Navigation buttons
        JButton homeBtn = createNavButton("🏠 Home", _ -> showPanel("home"));
        JButton productsBtn = createNavButton("📦 Products", _ -> showPanel("products"));
        JButton ordersBtn = createNavButton("📋 Orders", _ -> showPanel("orders"));
        JButton suppliersBtn = createNavButton("👥 Suppliers", _ -> showPanel("suppliers"));
        JButton mfgBtn = createNavButton("⚙️ Manufacturing", _ -> showPanel("manufacturing"));
        JButton scanBtn = createNavButton("🔍 Scan Center", _ -> showPanel("scan"));
        sidebar.add(homeBtn);
        sidebar.add(productsBtn);
        sidebar.add(ordersBtn);
        sidebar.add(suppliersBtn);
        sidebar.add(mfgBtn);
        sidebar.add(scanBtn);
        sidebar.add(Box.createVerticalGlue());

        // Content Area with CardLayout
        contentPanel = new JPanel();
        cardLayout = new CardLayout();
        contentPanel.setLayout(cardLayout);

        // Creates panels for each section
        contentPanel.add(createDashboardPanel(), "home");
        contentPanel.add(createProductsPanel(), "products");
        contentPanel.add(createOrdersPanel(), "orders");
        contentPanel.add(createSuppliersPanel(), "suppliers");
        contentPanel.add(createManufacturingPanel(), "manufacturing");
        contentPanel.add(createScanCenterPanel(), "scan");

        // Main layout
        add(sidebar, BorderLayout.WEST);
        add(new JScrollPane(contentPanel), BorderLayout.CENTER);

        // Window listener
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });

        // Initial panel and status update
        showPanel("home");
        updateStatus("Ready. Loaded from CSV files.");
        setVisible(true);
    }

    private JButton createNavButton(String text, ActionListener listener) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setBackground(PRIMARY_COLOR);
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        btn.setFont(new Font("Arial", Font.PLAIN, 12));
        btn.addActionListener(listener);
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(41, 128, 185));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(PRIMARY_COLOR);
            }
        });
        return btn;
    }

    private void showPanel(String panelName) {
        cardLayout.show(contentPanel, panelName);
        updateStatus("Switched to " + panelName + " view.");
        // Refresh current table if applicable
        if (currentTable != null) {
            switch (panelName) {
                case "products" ->
                    refreshProductsTable();
                case "orders" ->
                    refreshOrdersTable();
                case "suppliers" ->
                    refreshSuppliersTable();
                case "manufacturing" ->
                    refreshManufacturingTables();
                default -> {
                }
            }
        }
    }

    private void updateStatus(String message) {
        statusBar.setText(message + " | " + new SimpleDateFormat("HH:mm:ss").format(new Date()));
    }

    private void confirmExit() {
        int confirm = JOptionPane.showConfirmDialog(this, "Save changes and exit?", "Exit", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            manager.shutdown();
            System.exit(0);
        }
    }

    // ---------------- Dashboard Panel ----------------
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Metrics Grid
        JPanel metrics = new JPanel(new GridLayout(2, 3, 10, 10));
        metrics.setBorder(BorderFactory.createTitledBorder("Key Metrics"));

        // Initial calculations (these are used only for the initial display)
        int lowStockCount = (int) manager.getProducts().stream().filter(Product::isLowStock).count();
        int pendingOrders = (int) manager.getOrders().stream().filter(o -> "Pending".equals(o.getStatus())).count();
        int pendingWOs = (int) manager.getWorkOrders().stream().filter(wo -> "Pending".equals(wo.getStatus())).count();

        JLabel lowStockLabel = new JLabel("Low Stock Items: " + lowStockCount, SwingConstants.CENTER);
        lowStockLabel.setOpaque(true);
        lowStockLabel.setBackground(WARNING_COLOR);
        lowStockLabel.setForeground(Color.BLACK);
        lowStockLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel ordersLabel = new JLabel("Pending Orders: " + pendingOrders, SwingConstants.CENTER);
        ordersLabel.setOpaque(true);
        ordersLabel.setBackground(PRIMARY_COLOR);
        ordersLabel.setForeground(Color.WHITE);
        ordersLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel woLabel = new JLabel("Pending Work Orders: " + pendingWOs, SwingConstants.CENTER);
        woLabel.setOpaque(true);
        woLabel.setBackground(SUCCESS_COLOR);
        woLabel.setForeground(Color.WHITE);
        woLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel totalProducts = new JLabel("Total Products: " + manager.getProducts().size(), SwingConstants.CENTER);
        totalProducts.setOpaque(true);
        totalProducts.setBackground(SECONDARY_COLOR);
        totalProducts.setForeground(Color.WHITE);
        totalProducts.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel totalOrders = new JLabel("Total Orders: " + manager.getOrders().size(), SwingConstants.CENTER);
        totalOrders.setOpaque(true);
        totalOrders.setBackground(SECONDARY_COLOR);
        totalOrders.setForeground(Color.WHITE);
        totalOrders.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel totalSuppliers = new JLabel("Total Suppliers: " + manager.getSuppliers().size(), SwingConstants.CENTER);
        totalSuppliers.setOpaque(true);
        totalSuppliers.setBackground(SECONDARY_COLOR);
        totalSuppliers.setForeground(Color.WHITE);
        totalSuppliers.setFont(new Font("Arial", Font.BOLD, 14));

        metrics.add(lowStockLabel);
        metrics.add(ordersLabel);
        metrics.add(woLabel);
        metrics.add(totalProducts);
        metrics.add(totalOrders);
        metrics.add(totalSuppliers);

        // Quick Actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        actions.setBorder(BorderFactory.createTitledBorder("Quick Actions"));
        JButton processAllBtn = new JButton("Process All Orders & WOs");
        processAllBtn.setBackground(SUCCESS_COLOR);
        processAllBtn.setForeground(Color.BLACK);
        processAllBtn.addActionListener(_ -> {
            manager.processOrders();
            List<String> woResults = manager.processAllWorkOrders();
            updateStatus("Processed orders and " + woResults.size() + " work orders.");
            JOptionPane.showMessageDialog(this, "Processing complete.\nWork Orders: " + String.join("\n", woResults));
            // Refresh dashboard metrics after processing (inline recalculation)
            lowStockLabel.setText("Low Stock Items: " + (int) manager.getProducts().stream().filter(Product::isLowStock).count());
            ordersLabel.setText("Pending Orders: " + (int) manager.getOrders().stream().filter(o -> "Pending".equals(o.getStatus())).count());
            woLabel.setText("Pending Work Orders: " + (int) manager.getWorkOrders().stream().filter(wo -> "Pending".equals(wo.getStatus())).count());
            totalProducts.setText("Total Products: " + manager.getProducts().size());
            totalOrders.setText("Total Orders: " + manager.getOrders().size());
            totalSuppliers.setText("Total Suppliers: " + manager.getSuppliers().size());
        });
        JButton refreshBtn = new JButton("Refresh Dashboard");
        refreshBtn.addActionListener(_ -> {
            // Recalculate and update inline
            lowStockLabel.setText("Low Stock Items: " + (int) manager.getProducts().stream().filter(Product::isLowStock).count());
            ordersLabel.setText("Pending Orders: " + (int) manager.getOrders().stream().filter(o -> "Pending".equals(o.getStatus())).count());
            woLabel.setText("Pending Work Orders: " + (int) manager.getWorkOrders().stream().filter(wo -> "Pending".equals(wo.getStatus())).count());
            totalProducts.setText("Total Products: " + manager.getProducts().size());
            totalOrders.setText("Total Orders: " + manager.getOrders().size());
            totalSuppliers.setText("Total Suppliers: " + manager.getSuppliers().size());
            updateStatus("Dashboard refreshed.");
        });
        actions.add(processAllBtn);
        actions.add(refreshBtn);

        panel.add(metrics, BorderLayout.NORTH);
        panel.add(actions, BorderLayout.SOUTH);

        // Simple "Chart" (text-based)
        JTextArea summary = new JTextArea("Recent Activity:\n- No recent logs displayed.\n- Use Scan Center for detailed history.");
        summary.setEditable(false);
        summary.setFont(new Font("Monospaced", Font.PLAIN, 12));
        panel.add(new JScrollPane(summary), BorderLayout.CENTER);

        return panel;
    }

    // ---------------- Products Panel ----------------
    private JPanel createProductsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Search and Buttons
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(20);
        searchField.setToolTipText("Search by name, category, or barcode");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filterProducts();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterProducts();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterProducts();
            }
        });
        topPanel.add(new JLabel("Search: "));
        topPanel.add(searchField);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addBtn = new JButton("Add Product");
        addBtn.setBackground(PRIMARY_COLOR);
        addBtn.setForeground(Color.BLACK);
        addBtn.addActionListener(_ -> showAddProductDialog());
        JButton editBtn = new JButton("Edit Selected");
        editBtn.addActionListener(_ -> showEditProductDialog());
        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.setBackground(DANGER_COLOR);
        deleteBtn.setForeground(Color.BLACK);
        deleteBtn.addActionListener(_ -> removeProduct());
        JButton importBtn = new JButton("Import CSV");
        importBtn.addActionListener(_ -> importCSV());
        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(importBtn);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.add(topPanel, BorderLayout.WEST);
        headerPanel.add(btnPanel, BorderLayout.EAST);
        panel.add(headerPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Name", "Category", "Qty", "Threshold", "Price", "Supplier ID", "Barcode"};
        currentModel = new DefaultTableModel(columns, 0);
        currentTable = new JTable(currentModel);
        currentTable.setRowSorter(new TableRowSorter<>(currentModel));
        currentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        currentTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (!isSelected) {
                    int modelRow = table.convertRowIndexToModel(row);  // convert view index → model index
                    if (modelRow >= 0 && modelRow < filteredProducts.size()) {
                        Product p = filteredProducts.get(modelRow);
                        if (p.isLowStock()) {
                            c.setBackground(WARNING_COLOR);
                        } else {
                            c.setBackground(Color.WHITE);
                        }
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                } else {
                    c.setBackground(table.getSelectionBackground());   // keep selection highlight
                }

                return c;
            }
        });
        panel.add(new JScrollPane(currentTable), BorderLayout.CENTER);

        refreshProductsTable();
        return panel;
    }

    private void filterProducts() {
        String query = searchField.getText().trim();
        filteredProducts = manager.searchProducts(query);
        refreshProductsTable();
    }

    private void refreshProductsTable() {
        currentModel.setRowCount(0);
        List<Product> productsToShow = filteredProducts.isEmpty() ? manager.getProducts() : filteredProducts;
        for (Product p : productsToShow) {
            currentModel.addRow(new Object[]{
                p.getId(), p.getName(), p.getCategory(), p.getQuantity(),
                p.getLowStockThreshold(), p.getPrice(), p.getSupplierId(), p.getBarcode()
            });
        }
        updateStatus(productsToShow.size() + " products displayed.");
    }

    // Dialogs for Products
    private void showAddProductDialog() {
        JDialog dialog = createFormDialog("Add Product", 400, 500);
        JPanel form = createFormPanel(new String[]{"Name*", "Description", "Category", "Quantity", "Price", "Threshold", "Supplier ID", "Barcode"});
        dialog.add(form, BorderLayout.CENTER);
        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(_ -> {
            try {
                JTextField[] fields = getFieldsFromForm(form);
                String name = fields[0].getText().trim();
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Name is required.");
                    return;
                }
                int qty = Integer.parseInt(fields[3].getText().trim());
                double price = Double.parseDouble(fields[4].getText().trim());
                int thresh = Integer.parseInt(fields[5].getText().trim());
                int supId = Integer.parseInt(fields[6].getText().trim());
                String barcode = fields[7].getText().trim();
                manager.addProduct(name, fields[1].getText().trim(), fields[2].getText().trim(),
                        qty, price, thresh, supId, barcode);
                refreshProductsTable();
                updateStatus("Product added.");
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid numeric input: " + ex.getMessage());
            } catch (HeadlessException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid input: " + ex.getMessage());
            }
        });
        dialog.add(saveBtn, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showEditProductDialog() {
        int row = currentTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a product.");
            return;
        }
        int modelRow = currentTable.convertRowIndexToModel(row);
        int id = (int) currentModel.getValueAt(modelRow, 0);
        Product p = manager.findProductById(id);
        if (p == null) {
            return;
        }

        JDialog dialog = createFormDialog("Edit Product", 400, 300);
        JPanel form = createFormPanel(new String[]{"Name*", "Quantity", "Price", "Barcode"});
        JTextField[] fields = getFieldsFromForm(form);
        fields[0].setText(p.getName());
        fields[1].setText(String.valueOf(p.getQuantity()));
        fields[2].setText(String.valueOf(p.getPrice()));
        fields[3].setText(p.getBarcode());
        dialog.add(form, BorderLayout.CENTER);
        JButton saveBtn = new JButton("Update");
        saveBtn.addActionListener(_ -> {
            try {
                String name = fields[0].getText().trim();
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Name is required.");
                    return;
                }
                int qty = Integer.parseInt(fields[1].getText().trim());
                double price = Double.parseDouble(fields[2].getText().trim());
                String barcode = fields[3].getText().trim();
                manager.editProduct(id, name, qty, price, barcode);
                refreshProductsTable();
                updateStatus("Product updated.");
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid numeric input: " + ex.getMessage());
            } catch (HeadlessException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid input: " + ex.getMessage());
            }
        });
        dialog.add(saveBtn, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void removeProduct() {
        int row = currentTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a product.");
            return;
        }
        int modelRow = currentTable.convertRowIndexToModel(row);
        int id = (int) currentModel.getValueAt(modelRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this product?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            manager.removeProduct(id);
            refreshProductsTable();
            updateStatus("Product deleted.");
        }
    }

    private void importCSV() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                manager.importFromCSV(chooser.getSelectedFile().getAbsolutePath());
                refreshProductsTable();
                updateStatus("CSV imported.");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Import failed: " + e.getMessage());
            }
        }
    }

    // Helper for forms
    private JDialog createFormDialog(String title, int width, int height) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(width, height);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        return dialog;
    }

    private JPanel createFormPanel(String[] labels) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        JTextField[] fields = new JTextField[labels.length];
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            JLabel label = new JLabel(labels[i] + ":");
            panel.add(label, gbc);
            gbc.gridx = 1;
            fields[i] = new JTextField(15);
            if (labels[i].contains("Quantity") || labels[i].contains("Threshold")) {
                fields[i].setText("0");
            }
            if (labels[i].contains("Price")) {
                fields[i].setText("0.0");
            }
            if (labels[i].contains("Supplier")) {
                fields[i].setText("0");
            }
            panel.add(fields[i], gbc);
        }
        // Stores fields in panel; extraction in getFieldsFromForm
        return panel;
    }

    private JTextField[] getFieldsFromForm(JPanel panel) {
        // Extraction: Traverse components recursively to find JTextFields in order
        List<JTextField> fields = new ArrayList<>();
        extractTextFields(panel, fields);
        return fields.toArray(JTextField[]::new);
    }

    private void extractTextFields(Component component, List<JTextField> fields) {
        switch (component) {
            case JTextField jTextField ->
                fields.add(jTextField);
            case Container container -> {
                for (Component child : container.getComponents()) {
                    extractTextFields(child, fields);
                }
            }
            default -> {
            }
        }
    }

    // ---------------- Orders Panel ----------------
    private JPanel createOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Search (simple for orders - local field)
        JTextField orderSearch = new JTextField(20);
        orderSearch.setToolTipText("Search orders by customer or status");
        orderSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filterOrders(orderSearch);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterOrders(orderSearch);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterOrders(orderSearch);
            }
        });
        JPanel topPanel = new JPanel(new FlowLayout());
        topPanel.add(new JLabel("Search: "));
        topPanel.add(orderSearch);

        // Buttons + Reload
        JPanel btnPanel = new JPanel(new FlowLayout());
        JButton addOrderBtn = new JButton("Add Order");
        addOrderBtn.setBackground(PRIMARY_COLOR);
        addOrderBtn.setForeground(Color.BLACK);
        addOrderBtn.addActionListener(_ -> showAddOrderDialog());
        JButton processOrdersBtn = new JButton("Process All Orders");
        processOrdersBtn.setBackground(SUCCESS_COLOR);
        processOrdersBtn.setForeground(Color.BLACK);
        processOrdersBtn.addActionListener(_ -> {
            manager.processOrders();
            refreshOrdersTable();
            updateStatus("Orders processed.");
        });
        JButton cancelOrderBtn = new JButton("Cancel Selected");
        cancelOrderBtn.setBackground(DANGER_COLOR);
        cancelOrderBtn.setForeground(Color.BLACK);
        cancelOrderBtn.addActionListener(_ -> cancelSelectedOrder());
        JButton reloadBtn = new JButton("Reload Data");  // NEW: For testing
        reloadBtn.addActionListener(_ -> {
            manager.loadAllData();  // Reload from CSV
            refreshOrdersTable();
            updateStatus("Data reloaded from CSV.");
        });
        btnPanel.add(addOrderBtn);
        btnPanel.add(processOrdersBtn);
        btnPanel.add(cancelOrderBtn);
        btnPanel.add(reloadBtn);  // Add the button

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.add(topPanel, BorderLayout.WEST);
        headerPanel.add(btnPanel, BorderLayout.EAST);
        panel.add(headerPanel, BorderLayout.NORTH);

        // Table (existing)
        String[] columns = {"ID", "Customer", "Priority", "Status"};
        currentModel = new DefaultTableModel(columns, 0);
        currentTable = new JTable(currentModel);
        currentTable.setRowSorter(new TableRowSorter<>(currentModel));
        currentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // ... (keep the existing renderer code) ...

        JScrollPane tableScroll = new JScrollPane(currentTable);

        // NEW: Debug label below table
        JLabel debugLabel = new JLabel("Loaded: 0 orders | Check console for details", SwingConstants.CENTER);
        debugLabel.setForeground(Color.GRAY);
        debugLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(debugLabel, BorderLayout.CENTER);

        panel.add(tableScroll, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        refreshOrdersTable();  // Pass label to refresh
        return panel;
    }

    // Simple filter for orders
    private void filterOrders(JTextField searchField) {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            filteredOrders = manager.getOrders();
        } else {
            filteredOrders = manager.getOrders().stream()
                    .filter(o -> o.getCustomer().toLowerCase().contains(query) || o.getStatus().toLowerCase().contains(query))
                    .collect(Collectors.toList());
        }
        refreshOrdersTable();
    }

    private void refreshOrdersTable() {
        currentModel.setRowCount(0);
        List<Order> ordersToShow = filteredOrders.isEmpty() ? manager.getOrders() : filteredOrders;
        for (Order o : ordersToShow) {
            currentModel.addRow(new Object[]{o.getId(), o.getCustomer(), o.getPriority(), o.getStatus()});
        }
        updateStatus(ordersToShow.size() + " orders displayed.");
    }

    private void showAddOrderDialog() {
        JDialog dialog = createFormDialog("Add Order", 400, 400);
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        JTextField customerField = new JTextField(15);
        JComboBox<String> priorityBox = new JComboBox<>(new String[]{"1 (High)", "2 (Normal)", "3 (Low)"});
        JTextArea itemsArea = new JTextArea(8, 20);
        itemsArea.setText("Format: productId=quantity (one per line)\nExample:\n1=5\n2=10");
        JScrollPane itemsScroll = new JScrollPane(itemsArea);

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Customer*:"), gbc);
        gbc.gridx = 1;
        form.add(customerField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("Priority:"), gbc);
        gbc.gridx = 1;
        form.add(priorityBox, gbc);
        gbc.gridx = 0;
        gbc.gridy = 2;
        form.add(new JLabel("Items:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        form.add(itemsScroll, gbc);

        dialog.add(form, BorderLayout.CENTER);
        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(_ -> {
            String customer = customerField.getText().trim();
            if (customer.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Customer is required.");
                return;
            }
            try {
                Map<Integer, Integer> items = new HashMap<>();
                for (String line : itemsArea.getText().split("\\r?\\n")) {
                    String trimmed = line.trim();
                    if (trimmed.contains("=")) {
                        String[] parts = trimmed.split("=", 2);
                        items.put(Integer.valueOf(parts[0].trim()), Integer.valueOf(parts[1].trim()));
                    }
                }
                if (items.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "At least one item required.");
                    return;
                }
                int priority = priorityBox.getSelectedIndex() + 1;
                manager.acceptOrder(customer, priority, items);
                refreshOrdersTable();
                updateStatus("Order added.");
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid numeric input: " + ex.getMessage());
            } catch (HeadlessException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid input: " + ex.getMessage());
            }
        });
        dialog.add(saveBtn, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void cancelSelectedOrder() {
        int row = currentTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an order.");
            return;
        }
        int modelRow = currentTable.convertRowIndexToModel(row);
        int id = (int) currentModel.getValueAt(modelRow, 0);
        String status = (String) currentModel.getValueAt(modelRow, 3);
        if (!"Pending".equals(status)) {
            JOptionPane.showMessageDialog(this, "Only pending orders can be cancelled.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Cancel this order?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            manager.cancelOrder(id);
            refreshOrdersTable();
            updateStatus("Order cancelled.");
        }
    }

    // ---------------- Suppliers Panel ----------------
    private JPanel createSuppliersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel btnPanel = new JPanel(new FlowLayout());
        JButton addSupBtn = new JButton("Add Supplier");
        addSupBtn.setBackground(PRIMARY_COLOR);
        addSupBtn.setForeground(Color.BLACK);
        addSupBtn.addActionListener(_ -> showAddSupplierDialog());
        btnPanel.add(addSupBtn);
        panel.add(btnPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Name", "Phone"};
        currentModel = new DefaultTableModel(columns, 0);
        currentTable = new JTable(currentModel);
        currentTable.setRowSorter(new TableRowSorter<>(currentModel));
        currentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(currentTable), BorderLayout.CENTER);

        refreshSuppliersTable();
        return panel;
    }

    private void refreshSuppliersTable() {
        currentModel.setRowCount(0);
        for (Supplier s : manager.getSuppliers()) {
            currentModel.addRow(new Object[]{s.getId(), s.getName(), s.getPhone()});
        }
        updateStatus(manager.getSuppliers().size() + " suppliers displayed.");
    }

    private void showAddSupplierDialog() {
        JDialog dialog = createFormDialog("Add Supplier", 300, 200);
        JPanel form = createFormPanel(new String[]{"Name*", "Phone"});
        dialog.add(form, BorderLayout.CENTER);
        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(_ -> {
            try {
                JTextField[] fields = getFieldsFromForm(form);
                String name = fields[0].getText().trim();
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Name is required.");
                    return;
                }
                manager.addSupplier(name, fields[1].getText().trim());
                refreshSuppliersTable();
                updateStatus("Supplier added.");
                dialog.dispose();
            } catch (HeadlessException ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });
        dialog.add(saveBtn, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    // ---------------- Manufacturing Panel ----------------
    private JPanel createManufacturingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTabbedPane mfgTabs = new JTabbedPane();

        // Kits Sub-Panel
        JPanel kitsPanel = createSimpleTablePanel("Kits", new String[]{"ID", "Name", "Components", "Output ID", "Out Qty"},
                () -> {
                    currentModel.setRowCount(0);
                    for (Kit k : manager.getKits()) {
                        currentModel.addRow(new Object[]{k.getId(), k.getName(), k.getComponents().toString(),
                    k.getOutputProductId(), k.getOutputQtyPerKit()});
                    }
                });
        JButton createKitBtn = new JButton("Create Kit");
        createKitBtn.setBackground(PRIMARY_COLOR);
        createKitBtn.setForeground(Color.BLACK);
        createKitBtn.addActionListener(_ -> showCreateKitDialog());
        JButton assembleKitBtn = new JButton("Assemble Selected");
        assembleKitBtn.setBackground(SUCCESS_COLOR);
        assembleKitBtn.setForeground(Color.BLACK);
        assembleKitBtn.addActionListener(_ -> showAssembleKitDialog());
        JPanel kitBtns = new JPanel(new FlowLayout());
        kitBtns.add(createKitBtn);
        kitBtns.add(assembleKitBtn);
        kitsPanel.add(kitBtns, BorderLayout.NORTH);
        mfgTabs.add("Kits", kitsPanel);

        // BOMs Sub-Panel
        JPanel bomsPanel = createSimpleTablePanel("BOMs", new String[]{"ID", "Finished ID", "Components"},
                () -> {
                    currentModel.setRowCount(0);
                    for (BillOfMaterials b : manager.getBOMs()) {
                        currentModel.addRow(new Object[]{b.getId(), b.getFinishedProductId(), b.getComponentsPerUnit().toString()});
                    }
                });
        JButton createBOMBtn = new JButton("Create BOM");
        createBOMBtn.setBackground(PRIMARY_COLOR);
        createBOMBtn.setForeground(Color.BLACK);
        createBOMBtn.addActionListener(_ -> showCreateBOMDialog());
        JPanel bomBtns = new JPanel(new FlowLayout());
        bomBtns.add(createBOMBtn);
        bomsPanel.add(bomBtns, BorderLayout.NORTH);
        mfgTabs.add("BOMs", bomsPanel);

        // Work Orders Sub-Panel
        JPanel woPanel = createSimpleTablePanel("Work Orders", new String[]{"ID", "Finished ID", "Qty", "Status"},
                () -> {
                    currentModel.setRowCount(0);
                    for (WorkOrder w : manager.getWorkOrders()) {
                        currentModel.addRow(new Object[]{w.getId(), w.getFinishedProductId(), w.getQuantity(), w.getStatus()});
                    }
                });
        JButton createWOBtn = new JButton("Create WO");
        createWOBtn.setBackground(PRIMARY_COLOR);
        createWOBtn.setForeground(Color.BLACK);
        createWOBtn.addActionListener(_ -> showCreateWorkOrderDialog());
        JButton processWOBtn = new JButton("Process Selected");
        processWOBtn.setBackground(SUCCESS_COLOR);
        processWOBtn.setForeground(Color.BLACK);
        processWOBtn.addActionListener(_ -> {
            int row = currentTable.getSelectedRow();
            if (row >= 0) {
                int modelRow = currentTable.convertRowIndexToModel(row);
                int id = (int) currentModel.getValueAt(modelRow, 0);
                String msg = manager.processWorkOrder(id);
                JOptionPane.showMessageDialog(this, msg);
                refreshManufacturingTables();
            } else {
                JOptionPane.showMessageDialog(this, "Select a work order.");
            }
        });
        JButton processAllWOBtn = new JButton("Process All Pending");
        processAllWOBtn.setBackground(SUCCESS_COLOR);
        processAllWOBtn.setForeground(Color.BLACK);
        processAllWOBtn.addActionListener(_ -> {
            List<String> res = manager.processAllWorkOrders();
            JOptionPane.showMessageDialog(this, String.join("\n", res));
            refreshManufacturingTables();
        });
        JPanel woBtns = new JPanel(new FlowLayout());
        woBtns.add(createWOBtn);
        woBtns.add(processWOBtn);
        woBtns.add(processAllWOBtn);
        woPanel.add(woBtns, BorderLayout.NORTH);
        mfgTabs.add("Work Orders", woPanel);

        panel.add(mfgTabs, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createSimpleTablePanel(String title, String[] columns, Runnable refreshAction) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        currentModel = new DefaultTableModel(columns, 0);
        currentTable = new JTable(currentModel);
        currentTable.setRowSorter(new TableRowSorter<>(currentModel));
        currentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        p.add(new JScrollPane(currentTable), BorderLayout.CENTER);
        refreshAction.run();
        return p;
    }

    private void refreshManufacturingTables() {
        // For simplicity in tabs sharing, user can switch tabs or re-enter panel
        updateStatus("Manufacturing data refreshed.");
    }

    // Manufacturing Dialogs
    private void showCreateKitDialog() {
        JDialog dialog = createFormDialog("Create Kit", 400, 400);
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        JTextField nameField = new JTextField(15);
        JTextArea compsArea = new JTextArea(8, 20);
        compsArea.setText("Format: productId=quantity (one per line)\nExample:\n1=2\n3=1");
        JScrollPane compsScroll = new JScrollPane(compsArea);
        JTextField outputIdField = new JTextField("0");
        JTextField outputQtyField = new JTextField("1");

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Kit Name*:"), gbc);
        gbc.gridx = 1;
        form.add(nameField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("Components:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        form.add(compsScroll, gbc);
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 2;
        form.add(new JLabel("Output Product ID (0=none):"), gbc);
        gbc.gridx = 1;
        form.add(outputIdField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 3;
        form.add(new JLabel("Output Qty per Kit:"), gbc);
        gbc.gridx = 1;
        form.add(outputQtyField, gbc);

        dialog.add(form, BorderLayout.CENTER);
        JButton saveBtn = new JButton("Create");
        saveBtn.addActionListener(_ -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Name required.");
                return;
            }
            try {
                Map<Integer, Integer> comps = new HashMap<>();
                for (String line : compsArea.getText().split("\\r?\\n")) {
                    String trimmed = line.trim();
                    if (trimmed.contains("=")) {
                        String[] parts = trimmed.split("=", 2);
                        comps.put(Integer.valueOf(parts[0].trim()), Integer.valueOf(parts[1].trim()));
                    }
                }
                if (comps.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Components required.");
                    return;
                }
                int outId = Integer.parseInt(outputIdField.getText().trim());
                int outQty = Integer.parseInt(outputQtyField.getText().trim());
                manager.createKit(name, comps, outId, outQty);
                refreshManufacturingTables();
                updateStatus("Kit created.");
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid numeric input: " + ex.getMessage());
            } catch (HeadlessException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid input: " + ex.getMessage());
            }
        });
        dialog.add(saveBtn, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showAssembleKitDialog() {
        // Assumes currentTable is from kits tab; get selected row
        if (currentTable == null || currentTable.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Select a kit from the table.");
            return;
        }
        int row = currentTable.getSelectedRow();
        int modelRow = currentTable.convertRowIndexToModel(row);
        int kitId = (int) currentModel.getValueAt(modelRow, 0);
        String qtyStr = JOptionPane.showInputDialog(this, "Assemble how many kits?");
        if (qtyStr != null && !qtyStr.trim().isEmpty()) {
            try {
                int qty = Integer.parseInt(qtyStr.trim());
                if (qty <= 0) {
                    JOptionPane.showMessageDialog(this, "Quantity must be positive.");
                    return;
                }
                String res = manager.assembleKit(kitId, qty);
                JOptionPane.showMessageDialog(this, res);
                refreshManufacturingTables();
                updateStatus("Kit assembled.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid quantity: " + ex.getMessage());
            } catch (HeadlessException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void showCreateBOMDialog() {
        String idStr = JOptionPane.showInputDialog(this, "Finished Product ID:");
        if (idStr == null || idStr.trim().isEmpty()) {
            return;
        }
        try {
            int finishedId = Integer.parseInt(idStr.trim());
            JTextArea compsArea = new JTextArea(8, 30);
            compsArea.setText("Format: productId=qtyPerUnit (one per line)");
            JScrollPane sp = new JScrollPane(compsArea);
            int opt = JOptionPane.showConfirmDialog(this, new Object[]{"Components:", sp}, "Create BOM", JOptionPane.OK_CANCEL_OPTION);
            if (opt == JOptionPane.OK_OPTION) {
                Map<Integer, Integer> comps = new HashMap<>();
                for (String line : compsArea.getText().split("\\r?\\n")) {
                    String trimmed = line.trim();
                    if (trimmed.contains("=")) {
                        String[] parts = trimmed.split("=", 2);
                        comps.put(Integer.valueOf(parts[0].trim()), Integer.valueOf(parts[1].trim()));
                    }
                }
                if (!comps.isEmpty()) {
                    manager.createBOM(finishedId, comps);
                    refreshManufacturingTables();
                    updateStatus("BOM created.");
                } else {
                    JOptionPane.showMessageDialog(this, "No components provided.");
                }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Product ID: " + ex.getMessage());
        } catch (HeadlessException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void showCreateWorkOrderDialog() {
        String idStr = JOptionPane.showInputDialog(this, "Finished Product ID:");
        if (idStr == null || idStr.trim().isEmpty()) {
            return;
        }
        try {
            int finishedId = Integer.parseInt(idStr.trim());
            String qtyStr = JOptionPane.showInputDialog(this, "Quantity to produce:");
            if (qtyStr != null && !qtyStr.trim().isEmpty()) {
                int qty = Integer.parseInt(qtyStr.trim());
                if (qty <= 0) {
                    JOptionPane.showMessageDialog(this, "Quantity must be positive.");
                    return;
                }
                manager.createWorkOrder(finishedId, qty);
                refreshManufacturingTables();
                updateStatus("Work order created.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
        } catch (HeadlessException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    // ---------------- Scan Center Panel ----------------
    private JPanel createScanCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel title = new JLabel("Scan Center - Barcode & QR Processing", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(PRIMARY_COLOR);
        panel.add(title, BorderLayout.NORTH);

        // Scan Input Area
        JPanel scanArea = new JPanel(new BorderLayout());
        JLabel scanLabel = new JLabel("Scan Barcode/ID (Press Enter to process):", SwingConstants.CENTER);
        scanLabel.setFont(new Font("Arial", Font.BOLD, 16));
        JTextField scanField = new JTextField();
        scanField.setFont(new Font("Arial", Font.PLAIN, 18));
        scanField.setHorizontalAlignment(JTextField.CENTER);
        scanField.addActionListener(_ -> processSingleScan(scanField));
        scanArea.add(scanLabel, BorderLayout.NORTH);
        scanArea.add(scanField, BorderLayout.CENTER);

        // Action Buttons
        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton addStockBtn = new JButton("+1 Stock (Receipt)");
        addStockBtn.setBackground(SUCCESS_COLOR);
        addStockBtn.setForeground(Color.BLACK);
        addStockBtn.addActionListener(_ -> adjustStockOnScan(scanField, 1));
        JButton removeStockBtn = new JButton("-1 Stock (Issue)");
        removeStockBtn.setBackground(DANGER_COLOR);
        removeStockBtn.setForeground(Color.BLACK);
        removeStockBtn.addActionListener(_ -> adjustStockOnScan(scanField, -1));
        JButton lookupBtn = new JButton("Lookup Only");
        lookupBtn.setBackground(SECONDARY_COLOR);
        lookupBtn.setForeground(Color.BLACK);
        lookupBtn.addActionListener(_ -> processSingleScan(scanField));
        JButton batchBtn = new JButton("Batch Mode");
        batchBtn.setBackground(PRIMARY_COLOR);
        batchBtn.setForeground(Color.BLACK);
        batchBtn.addActionListener(_ -> showBatchScanDialog());
        JButton simBtn = new JButton("Simulate Camera");
        simBtn.setBackground(WARNING_COLOR);
        simBtn.setForeground(Color.BLACK);
        simBtn.addActionListener(_ -> simulateCameraScan());
        actionBtns.add(addStockBtn);
        actionBtns.add(removeStockBtn);
        actionBtns.add(lookupBtn);
        actionBtns.add(batchBtn);
        actionBtns.add(simBtn);
        scanArea.add(actionBtns, BorderLayout.SOUTH);

        // History Log
        historyLog = new JTextArea();
        historyLog.setEditable(false);
        historyLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        historyLog.setText("Scan History:\n(Scans will appear here with timestamps)\n");
        JScrollPane logScroll = new JScrollPane(historyLog);
        logScroll.setPreferredSize(new Dimension(0, 200));
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.add(new JLabel("History Log:", SwingConstants.CENTER), BorderLayout.NORTH);
        logPanel.add(logScroll, BorderLayout.CENTER);
        JPanel logBtns = new JPanel(new FlowLayout());
        JButton clearLogBtn = new JButton("Clear Log");
        clearLogBtn.addActionListener(_ -> historyLog.setText("Scan History:\n(Cleared)\n"));
        JButton exportLogBtn = new JButton("Export to CSV");
        exportLogBtn.addActionListener(_ -> {
            try {
                exportScanHistory();
            } catch (FileNotFoundException ex) {
            }
        });
        logBtns.add(clearLogBtn);
        logBtns.add(exportLogBtn);
        logPanel.add(logBtns, BorderLayout.SOUTH);

        panel.add(scanArea, BorderLayout.CENTER);
        panel.add(logPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void processSingleScan(JTextField field) {
        String scan = field.getText().trim();
        if (scan.isEmpty()) {
            return;
        }
        String result = manager.processScan(scan);
        String timestamp = new SimpleDateFormat("HH:mm:ss").format(new Date());
        historyLog.append("[" + timestamp + "] " + scan + " -> " + result + "\n");
        historyLog.setCaretPosition(historyLog.getDocument().getLength());
        field.setText("");
        updateStatus("Scanned: " + scan);
    }

    private void adjustStockOnScan(JTextField field, int delta) {
        String scan = field.getText().trim();
        if (scan.isEmpty()) {
            return;
        }
        String result = manager.adjustStockOnScan(scan, delta);
        String timestamp = new SimpleDateFormat("HH:mm:ss").format(new Date());
        historyLog.append("[" + timestamp + "] " + scan + " (" + (delta > 0 ? "+" : "") + delta + ") -> " + result + "\n");
        historyLog.setCaretPosition(historyLog.getDocument().getLength());
        field.setText("");
        updateStatus("Stock adjusted for: " + scan);
    }

    private void showBatchScanDialog() {
        JTextArea batchArea = new JTextArea(10, 40);
        batchArea.setText("Enter multiple scans, one per line:");
        JScrollPane sp = new JScrollPane(batchArea);
        int opt = JOptionPane.showConfirmDialog(this, sp, "Batch Scan", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            String[] scans = batchArea.getText().split("\\r?\\n");
            StringBuilder sb = new StringBuilder();
            String timestamp = new SimpleDateFormat("HH:mm:ss").format(new Date());
            for (String s : scans) {
                String trimmed = s.trim();
                if (!trimmed.isEmpty()) {
                    String res = manager.processScan(trimmed);
                    sb.append("[").append(timestamp).append("] ").append(trimmed).append(" -> ").append(res).append("\n");
                }
            }
            historyLog.append(sb.toString());
            historyLog.setCaretPosition(historyLog.getDocument().getLength());
            updateStatus("Batch scan complete: " + Arrays.stream(scans).map(String::trim).filter(t -> !t.isEmpty()).count() + " items.");
        }
    }

    private void simulateCameraScan() {
        // Generate random product barcode/ID
        List<Product> prods = manager.getProducts();
        if (prods.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No products for simulation.");
            return;
        }
        Random rand = new Random();
        Product randomProd = prods.get(rand.nextInt(prods.size()));
        String simScan = randomProd.getBarcode().isEmpty() ? String.valueOf(randomProd.getId()) : randomProd.getBarcode();
        // Auto-process as lookup
        String result = manager.processScan(simScan);
        String timestamp = new SimpleDateFormat("HH:mm:ss").format(new Date());
        historyLog.append("[" + timestamp + "] SimCam: " + simScan + " -> " + result + "\n");
        historyLog.setCaretPosition(historyLog.getDocument().getLength());
        updateStatus("Simulated camera scan: " + simScan);
    }

    private void exportScanHistory() throws FileNotFoundException {
        // Simple export of log to CSV (append to SCAN_LOG_FILE handled in manager)
        try {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try (PrintWriter writer = new PrintWriter(chooser.getSelectedFile())) {
                    writer.println("Timestamp,Scan,Result");
                    // Parse log text (simple split)
                    String[] lines = historyLog.getText().split("\n");
                    for (String line : lines) {
                        if (line.contains("] ") && line.contains(" -> ")) {
                            String[] parts = line.split("] ", 2);
                            String time = parts[0].substring(1); // remove leading [
                            String rest = parts[1];
                            String[] scanRes = rest.split(" -> ", 2);
                            if (scanRes.length == 2) {
                                writer.println(time + "," + escapeCSVValue(scanRes[0]) + "," + escapeCSVValue(scanRes[1]));
                            }
                        }
                    }
                }
                updateStatus("Scan history exported.");
            }
        } catch (HeadlessException e) {
            JOptionPane.showMessageDialog(this, "Export failed: " + e.getMessage());
        }
    }

    // Helper method for CSV escape in GUI (duplicate method but in local)
    private String escapeCSVValue(String value) {
        if (value == null) {
            return "";
        }
        value = value.replace("\"", "\"\"");
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            value = "\"" + value + "\"";
        }
        return value;
    }

    // ---------------- Main Method ----------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ClassNotFoundException | IllegalAccessException | InstantiationException | UnsupportedLookAndFeelException e) {
            }
            new EnhancedInventorySystem();
        });
    }
}
