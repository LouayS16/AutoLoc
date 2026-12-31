package tn.esprit.autoloc.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.dto.TopClientDTO;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {
    Optional<Client> findByNomAndPrenom(String nom, String prenom);
    Optional<Client> findFirstByNomAndPrenom(String nom, String prenom);

    // JPQL: top N clients par nombre de réservations
    @Query("SELECT new tn.esprit.autoloc.dto.TopClientDTO(" +
           "c.idClient, c.nom, c.prenom, c.email, c.telephone, c.numPermis, COUNT(r)) " +
           "FROM Client c LEFT JOIN c.reservations r " +
           "GROUP BY c.idClient, c.nom, c.prenom, c.email, c.telephone, c.numPermis " +
           "ORDER BY COUNT(r) DESC")
    List<TopClientDTO> findTopClientsByReservations(Pageable pageable);
}
