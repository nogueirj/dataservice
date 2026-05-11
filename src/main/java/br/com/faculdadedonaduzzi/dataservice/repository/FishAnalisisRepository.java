package br.com.faculdadedonaduzzi.dataservice.repository;

import br.com.faculdadedonaduzzi.dataservice.entity.FishAnalisysEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FishAnalisisRepository extends JpaRepository<FishAnalisysEntity, Long> {
}
