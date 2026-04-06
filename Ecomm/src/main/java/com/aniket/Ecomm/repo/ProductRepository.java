package com.aniket.Ecomm.repo;

import com.aniket.Ecomm.model.Product;
import com.aniket.Ecomm.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository  extends JpaRepository<Product,Long> {
}
