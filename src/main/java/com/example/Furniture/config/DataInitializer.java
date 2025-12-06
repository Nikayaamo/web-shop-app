package com.example.Furniture.config;

import com.example.Furniture.entity.Category;
import com.example.Furniture.entity.FurnitureItem;
import com.example.Furniture.entity.User;
import com.example.Furniture.repository.CategoryRepository;
import com.example.Furniture.repository.FurnitureItemRepository;
import com.example.Furniture.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final CategoryRepository categoryRepository;
    private final FurnitureItemRepository furnitureItemRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Create default admin user if no users exist
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@furniture.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(User.Role.ADMIN);
            admin.setEnabled(true);
            userRepository.save(admin);
            System.out.println("Default admin user created: username=admin, password=admin123");
        }
        
        if (categoryRepository.count() == 0) {
            initializeData();
        }

        // Ensure existing furniture items have imageUrl set (use defaults if missing)
        assignDefaultImagesIfMissing();
    }

    private void assignDefaultImagesIfMissing() {
        java.util.List<FurnitureItem> items = furnitureItemRepository.findAll();
        if (items == null || items.isEmpty()) return;

        String[] defaults = new String[]{"1furniture.jpg","2furniture.webp","3furniture.webp","4furniture.webp","5furniture.webp","6furniture.JPG"};
        int idx = 0;
        boolean changed = false;
        for (FurnitureItem it : items) {
            if (it.getImageUrl() == null || it.getImageUrl().trim().isEmpty()) {
                it.setImageUrl(defaults[idx % defaults.length]);
                idx++;
                changed = true;
            }
        }
        if (changed) {
            try {
                furnitureItemRepository.saveAll(items);
                System.out.println("Assigned default images to furniture items missing imageUrl.");
            } catch (Exception ex) {
                System.err.println("Warning: could not assign default images to DB (" + ex.getMessage() + "). Continuing without failing startup.");
            }
        }
    }

    private void initializeData() {
        // Create Categories
        Category livingRoom = new Category();
        livingRoom.setName("Living Room");
        livingRoom.setDescription("Comfortable and stylish furniture for your living space");
        livingRoom = categoryRepository.save(livingRoom);

        Category bedroom = new Category();
        bedroom.setName("Bedroom");
        bedroom.setDescription("Elegant bedroom furniture for a peaceful sleep");
        bedroom = categoryRepository.save(bedroom);

        Category kitchen = new Category();
        kitchen.setName("Kitchen");
        kitchen.setDescription("Functional and modern kitchen furniture");
        kitchen = categoryRepository.save(kitchen);

        Category office = new Category();
        office.setName("Office");
        office.setDescription("Professional office furniture for productivity");
        office = categoryRepository.save(office);

        Category dining = new Category();
        dining.setName("Dining Room");
        dining.setDescription("Beautiful dining sets for family gatherings");
        dining = categoryRepository.save(dining);

        // Create 10 Furniture Items with full characteristics
        FurnitureItem item1 = new FurnitureItem();
        item1.setName("Modern Leather Sofa");
        item1.setDescription("A luxurious 3-seater leather sofa with elegant design and comfortable cushions. Perfect for modern living rooms.");
        item1.setPrice(new BigDecimal("1299.99"));
        item1.setMaterial("Genuine Leather");
        item1.setColor("Brown");
        item1.setStockQuantity(5);
        item1.setCategory(livingRoom);
        item1.setImageUrl("1furniture.jpg");
        item1.setImageUrl2("2furniture.webp");
        item1.setImageUrl3("3furniture.webp");
        item1.setWidth("210 cm");
        item1.setDepth("95 cm");
        item1.setHeight("85 cm");
        item1.setWeight("120 kg");
        item1.setUpholstery("Genuine Leather");
        item1.setCountry("Italy");
        item1.setWarranty("5 years");
        item1.setMaxLoad("300 kg");
        item1.setBestseller(true);
        item1.setInStock(true);
        item1.setDiscountPercent(0);
        furnitureItemRepository.save(item1);

        FurnitureItem item2 = new FurnitureItem();
        item2.setName("Contemporary Fabric Sofa");
        item2.setDescription("Stylish fabric sofa with soft cushions and modern design. Available in multiple colors.");
        item2.setPrice(new BigDecimal("899.99"));
        item2.setMaterial("Premium Fabric");
        item2.setColor("Gray");
        item2.setStockQuantity(8);
        item2.setCategory(livingRoom);
        item2.setImageUrl("2furniture.webp");
        item2.setImageUrl2("1furniture.jpg");
        item2.setImageUrl3("4furniture.webp");
        item2.setImageUrl4("5furniture.webp");
        item2.setWidth("190 cm");
        item2.setDepth("85 cm");
        item2.setHeight("80 cm");
        item2.setWeight("90 kg");
        item2.setUpholstery("Premium Polyester Fabric");
        item2.setCountry("Germany");
        item2.setWarranty("3 years");
        item2.setMaxLoad("280 kg");
        item2.setIsNew(true);
        item2.setInStock(true);
        item2.setDiscountPercent(15);
        furnitureItemRepository.save(item2);

        FurnitureItem item3 = new FurnitureItem();
        item3.setName("King Size Wooden Bed");
        item3.setDescription("Elegant king-size bed made from solid oak wood. Includes headboard and footboard.");
        item3.setPrice(new BigDecimal("1599.99"));
        item3.setMaterial("Solid Oak Wood");
        item3.setColor("Natural Wood");
        item3.setStockQuantity(3);
        item3.setCategory(bedroom);
        item3.setImageUrl("3furniture.webp");
        item3.setImageUrl2("4furniture.webp");
        item3.setWidth("180 cm");
        item3.setDepth("200 cm");
        item3.setHeight("120 cm");
        item3.setWeight("250 kg");
        item3.setCountry("Germany");
        item3.setWarranty("10 years");
        item3.setMaxLoad("500 kg");
        item3.setBestseller(true);
        item3.setInStock(true);
        item3.setDiscountPercent(0);
        furnitureItemRepository.save(item3);

        FurnitureItem item4 = new FurnitureItem();
        item4.setName("Queen Size Upholstered Bed");
        item4.setDescription("Comfortable queen-size bed with soft upholstered headboard. Modern and elegant design.");
        item4.setPrice(new BigDecimal("1199.99"));
        item4.setMaterial("Upholstered Fabric");
        item4.setColor("Navy Blue");
        item4.setStockQuantity(6);
        item4.setCategory(bedroom);
        item4.setImageUrl("4furniture.webp");
        item4.setImageUrl2("3furniture.webp");
        item4.setImageUrl3("2furniture.webp");
        item4.setWidth("160 cm");
        item4.setDepth("200 cm");
        item4.setHeight("110 cm");
        item4.setWeight("200 kg");
        item4.setUpholstery("Premium Linen Fabric");
        item4.setCountry("France");
        item4.setWarranty("5 years");
        item4.setMaxLoad("400 kg");
        item4.setIsNew(true);
        item4.setInStock(true);
        item4.setDiscountPercent(10);
        furnitureItemRepository.save(item4);

        FurnitureItem item5 = new FurnitureItem();
        item5.setName("Modern Dining Table");
        item5.setDescription("Large dining table that seats 8 people. Made from high-quality wood with a smooth finish.");
        item5.setPrice(new BigDecimal("899.99"));
        item5.setMaterial("Hardwood");
        item5.setColor("Walnut");
        item5.setStockQuantity(4);
        item5.setCategory(dining);
        item5.setImageUrl("5furniture.webp");
        item5.setImageUrl2("1furniture.jpg");
        item5.setWidth("200 cm");
        item5.setDepth("100 cm");
        item5.setHeight("75 cm");
        item5.setWeight("80 kg");
        item5.setCountry("Sweden");
        item5.setWarranty("7 years");
        item5.setMaxLoad("200 kg");
        item5.setBestseller(true);
        item5.setInStock(true);
        item5.setDiscountPercent(0);
        furnitureItemRepository.save(item5);

        FurnitureItem item6 = new FurnitureItem();
        item6.setName("Ergonomic Office Chair");
        item6.setDescription("Comfortable ergonomic office chair with lumbar support and adjustable height. Perfect for long work hours.");
        item6.setPrice(new BigDecimal("349.99"));
        item6.setMaterial("Mesh and Plastic");
        item6.setColor("Black");
        item6.setStockQuantity(12);
        item6.setCategory(office);
        item6.setImageUrl("6furniture.JPG");
        item6.setImageUrl2("2furniture.webp");
        item6.setWidth("60 cm");
        item6.setDepth("60 cm");
        item6.setHeight("90-110 cm");
        item6.setWeight("12 kg");
        item6.setCountry("USA");
        item6.setWarranty("2 years");
        item6.setMaxLoad("150 kg");
        item6.setInStock(true);
        item6.setDiscountPercent(0);
        furnitureItemRepository.save(item6);

        FurnitureItem item7 = new FurnitureItem();
        item7.setName("Executive Desk");
        item7.setDescription("Spacious executive desk with drawers and cable management. Made from premium materials.");
        item7.setPrice(new BigDecimal("699.99"));
        item7.setMaterial("Wood and Metal");
        item7.setColor("Dark Brown");
        item7.setStockQuantity(7);
        item7.setCategory(office);
        item7.setImageUrl("5furniture.webp");
        item7.setImageUrl2("1furniture.jpg");
        item7.setWidth("160 cm");
        item7.setDepth("80 cm");
        item7.setHeight("75 cm");
        item7.setWeight("75 kg");
        item7.setCountry("Denmark");
        item7.setWarranty("5 years");
        item7.setMaxLoad("100 kg");
        item7.setBestseller(true);
        item7.setInStock(true);
        item7.setDiscountPercent(0);
        furnitureItemRepository.save(item7);

        FurnitureItem item8 = new FurnitureItem();
        item8.setName("Kitchen Storage Cabinet");
        item8.setDescription("Modern kitchen cabinet with multiple shelves and drawers. Perfect for organizing your kitchen.");
        item8.setPrice(new BigDecimal("599.99"));
        item8.setMaterial("MDF with Laminate");
        item8.setColor("White");
        item8.setStockQuantity(10);
        item8.setCategory(kitchen);
        item8.setImageUrl("2furniture.webp");
        item8.setImageUrl2("3furniture.webp");
        item8.setWidth("90 cm");
        item8.setDepth("50 cm");
        item8.setHeight("180 cm");
        item8.setWeight("60 kg");
        item8.setCountry("Poland");
        item8.setWarranty("2 years");
        item8.setMaxLoad("80 kg");
        item8.setIsNew(true);
        item8.setInStock(true);
        item8.setDiscountPercent(20);
        furnitureItemRepository.save(item8);

        FurnitureItem item9 = new FurnitureItem();
        item9.setName("Glass Coffee Table");
        item9.setDescription("Elegant glass-top coffee table with metal legs. Modern design that complements any living room.");
        item9.setPrice(new BigDecimal("449.99"));
        item9.setMaterial("Tempered Glass and Metal");
        item9.setColor("Clear Glass");
        item9.setStockQuantity(9);
        item9.setCategory(livingRoom);
        item9.setImageUrl("1furniture.jpg");
        item9.setImageUrl2("2furniture.webp");
        item9.setImageUrl3("5furniture.webp");
        item9.setWidth("120 cm");
        item9.setDepth("60 cm");
        item9.setHeight("45 cm");
        item9.setWeight("35 kg");
        item9.setCountry("Italy");
        item9.setWarranty("3 years");
        item9.setMaxLoad("60 kg");
        item9.setInStock(true);
        item9.setDiscountPercent(0);
        furnitureItemRepository.save(item9);

        FurnitureItem item10 = new FurnitureItem();
        item10.setName("Sliding Door Wardrobe");
        item10.setDescription("Spacious wardrobe with sliding doors and multiple compartments. Perfect for bedroom storage.");
        item10.setPrice(new BigDecimal("1299.99"));
        item10.setMaterial("Engineered Wood");
        item10.setColor("White");
        item10.setStockQuantity(4);
        item10.setCategory(bedroom);
        item10.setImageUrl("4furniture.webp");
        item10.setImageUrl2("3furniture.webp");
        item10.setImageUrl3("1furniture.jpg");
        item10.setImageUrl4("5furniture.webp");
        item10.setWidth("200 cm");
        item10.setDepth("60 cm");
        item10.setHeight("220 cm");
        item10.setWeight("180 kg");
        item10.setCountry("Czech Republic");
        item10.setWarranty("5 years");
        item10.setMaxLoad("100 kg");
        item10.setBestseller(true);
        item10.setInStock(true);
        item10.setDiscountPercent(0);
        furnitureItemRepository.save(item10);
    }
}

