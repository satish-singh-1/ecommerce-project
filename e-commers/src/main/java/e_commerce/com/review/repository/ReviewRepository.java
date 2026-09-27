package e_commerce.com.review.repository;

import e_commerce.com.product.entity.Product;
import e_commerce.com.review.entity.Review;
import e_commerce.com.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByProduct(Product product);

    List<Review> findByUser(User user);

    Optional<Review> findByUserAndProduct(User user, Product product);
}
