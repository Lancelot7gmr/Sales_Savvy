package com.example.demo.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.Entity.CartItem;

import jakarta.transaction.Transactional;

@Repository
public interface CartRepository extends JpaRepository<CartItem, Integer> {

    @Query("SELECT c FROM CartItem c WHERE c.userId.user_id = :userId AND c.productId.productId = :productId")
    Optional<CartItem> findByUserAndProduct(int userId, int productId);

    @Query("SELECT COALESCE(SUM(c.quantity), 0) FROM CartItem c WHERE c.userId.user_id = :userId")
    int countTotalItems(int userId);

    @Query("SELECT c FROM CartItem c JOIN FETCH c.productId p WHERE c.userId.user_id = :userId")
    List<CartItem> findCartItemsWithProductDetails(int userId);

    @Modifying
    @Query("UPDATE CartItem c SET c.quantity = :quantity WHERE c.id = :id")
    void updateQuantity(@Param("quantity") Integer quantity,
                        @Param("id") Integer id);

    @Modifying
    @Transactional
    @Query("DELETE FROM CartItem c WHERE c.userId.user_id = :userId AND c.productId.productId = :productId")
    void deleteCartItem(int userId, int productId);
    
    @Modifying
    @Query("DELETE FROM CartItem c WHERE c.userId.user_id = :userId")
    void deleteAllCartItemsById(int userId);
}