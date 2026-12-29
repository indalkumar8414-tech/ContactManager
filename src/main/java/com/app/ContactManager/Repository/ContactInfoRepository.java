package com.app.ContactManager.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.app.ContactManager.Model.ContactInfo;


@Repository
public interface ContactInfoRepository extends JpaRepository<ContactInfo, Long>{

}
