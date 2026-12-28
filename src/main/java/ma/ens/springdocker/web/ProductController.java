package ma.ens.springdocker.web;
import java.math.BigDecimal;
import java.net.URI;
import java.util.*;
import java.sql.*;
import javax.sql.DataSource;
import ma.ens.springdocker.entity.Product;
import ma.ens.springdocker.repository.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController
@RequestMapping("/api")
public class ProductController {
    private final ProductRepository products;
    private final DataSource datasource;
    public ProductController(ProductRepository products,DataSource datasource){this.products=products;this.datasource=datasource;}
    public record Input(String name,BigDecimal price) {}
    @GetMapping("/products")
    public List<Product> all(){return products.findAll(Sort.by("id"));}
    @GetMapping("/products/{id}")
    public Product one(@PathVariable("id") long id){return products.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Produit introuvable"));}
    @PostMapping("/products")
    public ResponseEntity<Product> create(@RequestBody Input input){
        validate(input);
        Product product=products.save(new Product(input.name().trim(),input.price()));
        return ResponseEntity.created(URI.create("/api/products/"+product.getId())).body(product);
    }
    @PutMapping("/products/{id}")
    public Product update(@PathVariable("id") long id,@RequestBody Input input){
        validate(input);Product p=one(id);p.setName(input.name().trim());p.setPrice(input.price());return products.save(p);
    }
    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> remove(@PathVariable("id") long id){products.delete(one(id));return ResponseEntity.noContent().build();}
    @GetMapping("/status")
    public Map<String,Object> status() throws SQLException {
        try(Connection c=datasource.getConnection()){
            return Map.of("status","UP","database",c.getMetaData().getDatabaseProductName(),"products",products.count());
        }
    }
    private void validate(Input i){
        if(i.name()==null||i.name().isBlank()||i.name().trim().length()>100||i.price()==null||i.price().signum()<0||i.price().compareTo(new BigDecimal("9999999999.99"))>0||i.price().stripTrailingZeros().scale()>2)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Nom et prix valides requis");
    }
}
