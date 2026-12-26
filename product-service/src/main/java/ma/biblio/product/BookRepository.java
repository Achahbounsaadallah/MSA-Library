package ma.biblio.product;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface BookRepository extends JpaRepository<Book, Long> {
    @Transactional
    @Modifying
    @Query("update Book b set b.stock = b.stock - 1 where b.id = :id and b.stock > 0")
    int reserve(@Param("id") Long id);

    @Transactional
    @Modifying
    @Query("update Book b set b.stock = b.stock + 1 where b.id = :id")
    int release(@Param("id") Long id);
}