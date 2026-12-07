package vn.iotstar.config;

import java.util.Date;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedRestData(CategoryRepository categoryRepository, ProductRepository productRepository) {
        return args -> {
            if (categoryRepository.count() > 0) {
                return;
            }
            Category men = categoryRepository.save(new Category(null, "Quần áo Nam", null, null));
            Category women = categoryRepository.save(new Category(null, "Quần áo Nữ", null, null));
            Category laptop = categoryRepository.save(new Category(null, "Laptop", null, null));
            Category phone = categoryRepository.save(new Category(null, "Điện thoại", null, null));

            productRepository.save(new Product(null, "Áo Sơ Mi Trắng", 50, 320000, null,
                    "Áo sơ mi cotton thoáng mát", 10, new Date(), (short) 1, men));
            productRepository.save(new Product(null, "Váy Midi Hoa Nhí", 30, 480000, null,
                    "Váy dáng suông phong cách Hàn Quốc", 5, new Date(), (short) 1, women));
            productRepository.save(new Product(null, "Laptop ThinkPad X1", 12, 28500000, null,
                    "Ultrabook nhẹ 1.1kg, RAM 16GB", 0, new Date(), (short) 1, laptop));
            productRepository.save(new Product(null, "iPhone 16 Pro", 20, 29990000, null,
                    "Chip A18 Pro, camera 48MP", 3, new Date(), (short) 1, phone));
        };
    }
}
