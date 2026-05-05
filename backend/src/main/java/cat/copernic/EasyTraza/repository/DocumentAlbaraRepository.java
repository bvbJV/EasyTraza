package cat.copernic.EasyTraza.repository;

import cat.copernic.EasyTraza.model.DocumentAlbara;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author bharr
 */

@Repository
public interface DocumentAlbaraRepository extends JpaRepository<DocumentAlbara, Long> {
    List<DocumentAlbara> findByAlbaraProveidorId(Long albaraId);
}
