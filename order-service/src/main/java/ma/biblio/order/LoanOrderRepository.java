package ma.biblio.order;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanOrderRepository extends JpaRepository<LoanOrder, Long> {
}