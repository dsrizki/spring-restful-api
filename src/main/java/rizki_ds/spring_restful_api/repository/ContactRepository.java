package rizki_ds.spring_restful_api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import rizki_ds.spring_restful_api.entity.Contact;
import rizki_ds.spring_restful_api.entity.User;

@Repository
public interface ContactRepository extends JpaRepository<Contact, String>, JpaSpecificationExecutor<Contact> {
	Optional<Contact> findFirstByUserAndId(User user, String contactId);
}
