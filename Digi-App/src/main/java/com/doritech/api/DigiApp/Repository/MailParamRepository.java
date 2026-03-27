package com.doritech.api.DigiApp.Repository;

import com.doritech.api.DigiApp.Entity.MailParamEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MailParamRepository extends JpaRepository<MailParamEntity, Long> {
}
