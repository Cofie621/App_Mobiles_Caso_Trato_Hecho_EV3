package cl.tratohecho.api.repository;

import cl.tratohecho.api.model.HistorialLogin;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistorialLoginRepository extends JpaRepository<HistorialLogin, Integer> {
}
