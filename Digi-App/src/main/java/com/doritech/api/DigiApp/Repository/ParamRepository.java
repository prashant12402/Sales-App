package com.doritech.api.DigiApp.Repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.doritech.api.DigiApp.Entity.ParamEntity;
import com.doritech.api.DigiApp.Entity.ParamEntityPk;

@Repository
@EnableJpaRepositories
public interface ParamRepository extends JpaRepository<ParamEntity, ParamEntityPk> {
   @Query(
      value = "select * from param where code = :code and serial = :serial",
      nativeQuery = true
   )
   List<ParamEntity> getParamDataByCodeAndSerial(String code, String serial);

   ParamEntity findByCode(String code);

   ParamEntity getParamByCodeAndSerial(String code, String serial);

   List<ParamEntity> findBySerial(String serial);
   
   @Query(value = "SELECT descp1 FROM purchase_fms.param_entity WHERE id = :id AND code = :code AND serial = :serial", nativeQuery = true)
   String findDescp1ByIdAndCodeAndSerial(@Param("id") int id, @Param("code") String code, @Param("serial") String serial);
}
