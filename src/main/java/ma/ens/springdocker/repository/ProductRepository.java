package ma.ens.springdocker.repository;
import ma.ens.springdocker.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ProductRepository extends JpaRepository<Product,Long> {}
