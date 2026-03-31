import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

abstract class Product {
    protected String id;
    protected String name;
    protected double price;

    public Product(String id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public abstract void displayInfo();
}

class PhysicalProduct extends Product {
    private double weight;

    public PhysicalProduct(String id, String name, double price, double weight) {
        super(id, name, price);
        this.weight = weight;
    }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }

    @Override
    public void displayInfo() {
        System.out.printf("[Vật lý] ID: %s | Tên: %s | Giá: %,.0f | Trọng lượng: %.2f kg\n", id, name, price, weight);
    }
}

class DigitalProduct extends Product {
    private double sizeInMB;

    public DigitalProduct(String id, String name, double price, double sizeInMB) {
        super(id, name, price);
        this.sizeInMB = sizeInMB;
    }

    public double getSizeInMB() { return sizeInMB; }
    public void setSizeInMB(double sizeInMB) { this.sizeInMB = sizeInMB; }

    @Override
    public void displayInfo() {
        System.out.printf("[Kỹ thuật số] ID: %s | Tên: %s | Giá: %,.0f | Dung lượng: %.2f MB\n", id, name, price, sizeInMB);
    }
}

class ProductDatabase {
    private static volatile ProductDatabase instance;
    private List<Product> products;

    private ProductDatabase() {
        products = new ArrayList<>();
    }

    public static ProductDatabase getInstance() {
        if (instance == null) {
            synchronized (ProductDatabase.class) {
                if (instance == null) {
                    instance = new ProductDatabase();
                }
            }
        }
        return instance;
    }

    public void addProduct(Product product) {
        products.add(product);
        System.out.println("-> Đã thêm sản phẩm thành công!");
    }

    public List<Product> getAllProducts() {
        return products;
    }

    public Product findProductById(String id) {
        for (Product p : products) {
            if (p.getId().equalsIgnoreCase(id)) {
                return p;
            }
        }
        return null;
    }

    public boolean deleteProduct(String id) {
        Product p = findProductById(id);
        if (p != null) {
            products.remove(p);
            return true;
        }
        return false;
    }
}

class ProductFactory {
    public static Product createProduct(int type, String id, String name, double price, double extraProperty) {
        switch (type) {
            case 1:
                return new PhysicalProduct(id, name, price, extraProperty);
            case 2:
                return new DigitalProduct(id, name, price, extraProperty);
            default:
                throw new IllegalArgumentException("Loại sản phẩm không hợp lệ!");
        }
    }
}

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ProductDatabase db = ProductDatabase.getInstance();
        int choice = -1;

        while (choice != 5) {
            System.out.println("\n---------------------- QUẢN LÝ SẢN PHẨM ----------------------");
            System.out.println("1. Thêm mới sản phẩm");
            System.out.println("2. Xem danh sách sản phẩm");
            System.out.println("3. Cập nhật thông tin sản phẩm");
            System.out.println("4. Xoá sản phẩm");
            System.out.println("5. Thoát");
            System.out.println("-----------------------------------------------------------------------");
            System.out.print("Lựa chọn của bạn: ");

            try {
                choice = Integer.parseInt(scanner.nextLine());
                System.out.println();

                switch (choice) {
                    case 1:
                        System.out.println("Chọn loại sản phẩm (1 - Vật lý | 2 - Kỹ thuật số): ");
                        int type = Integer.parseInt(scanner.nextLine());

                        if (type != 1 && type != 2) {
                            System.out.println("-> Loại sản phẩm không hợp lệ.");
                            break;
                        }

                        System.out.print("Nhập ID: ");
                        String id = scanner.nextLine();

                        if (db.findProductById(id) != null) {
                            System.out.println("-> Lỗi: ID sản phẩm đã tồn tại!");
                            break;
                        }

                        System.out.print("Nhập Tên sản phẩm: ");
                        String name = scanner.nextLine();
                        System.out.print("Nhập Giá: ");
                        double price = Double.parseDouble(scanner.nextLine());

                        double extraAttr = 0;
                        if (type == 1) {
                            System.out.print("Nhập Trọng lượng (kg): ");
                            extraAttr = Double.parseDouble(scanner.nextLine());
                        } else {
                            System.out.print("Nhập Dung lượng (MB): ");
                            extraAttr = Double.parseDouble(scanner.nextLine());
                        }

                        Product newProduct = ProductFactory.createProduct(type, id, name, price, extraAttr);
                        db.addProduct(newProduct);
                        break;

                    case 2:
                        List<Product> list = db.getAllProducts();
                        if (list.isEmpty()) {
                            System.out.println("-> Danh sách sản phẩm hiện đang trống.");
                        } else {
                            System.out.println("--- DANH SÁCH SẢN PHẨM ---");
                            for (Product p : list) {
                                p.displayInfo();
                            }
                        }
                        break;

                    case 3:
                        System.out.print("Nhập ID sản phẩm cần cập nhật: ");
                        String updateId = scanner.nextLine();
                        Product productToUpdate = db.findProductById(updateId);

                        if (productToUpdate != null) {
                            System.out.print("Nhập Tên mới (Bỏ trống để giữ nguyên): ");
                            String newName = scanner.nextLine();
                            if (!newName.trim().isEmpty()) {
                                productToUpdate.setName(newName);
                            }

                            System.out.print("Nhập Giá mới (Nhập -1 để giữ nguyên): ");
                            double newPrice = Double.parseDouble(scanner.nextLine());
                            if (newPrice != -1) {
                                productToUpdate.setPrice(newPrice);
                            }
                            if (productToUpdate instanceof PhysicalProduct) {
                                System.out.print("Nhập Trọng lượng mới (Nhập -1 để giữ nguyên): ");
                                double newWeight = Double.parseDouble(scanner.nextLine());
                                if (newWeight != -1) {
                                    ((PhysicalProduct) productToUpdate).setWeight(newWeight);
                                }
                            } else if (productToUpdate instanceof DigitalProduct) {
                                System.out.print("Nhập Dung lượng mới (Nhập -1 để giữ nguyên): ");
                                double newSize = Double.parseDouble(scanner.nextLine());
                                if (newSize != -1) {
                                    ((DigitalProduct) productToUpdate).setSizeInMB(newSize);
                                }
                            }
                            System.out.println("-> Cập nhật thông tin thành công!");
                        } else {
                            System.out.println("-> Lỗi: Không tìm thấy sản phẩm có ID " + updateId);
                        }
                        break;

                    case 4:
                        System.out.print("Nhập ID sản phẩm cần xóa: ");
                        String deleteId = scanner.nextLine();
                        if (db.deleteProduct(deleteId)) {
                            System.out.println("-> Đã xóa sản phẩm thành công!");
                        } else {
                            System.out.println("-> Lỗi: Không tìm thấy sản phẩm có ID " + deleteId);
                        }
                        break;

                    case 5:
                        System.out.println("Đang thoát chương trình...");
                        break;

                    default:
                        System.out.println("-> Lựa chọn không hợp lệ. Vui lòng thử lại!");
                }
            } catch (NumberFormatException e) {
                System.out.println("-> Lỗi nhập liệu: Vui lòng nhập đúng định dạng số.");
            } catch (Exception e) {
                System.out.println("-> Lỗi hệ thống: " + e.getMessage());
            }
        }
        scanner.close();
    }
}