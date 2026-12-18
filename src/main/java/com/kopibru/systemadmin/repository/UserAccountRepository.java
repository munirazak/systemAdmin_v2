package com.kopibru.systemadmin.repository;

import com.kopibru.systemadmin.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    Optional<UserAccount> findByLibraryId(String libraryId);
}
