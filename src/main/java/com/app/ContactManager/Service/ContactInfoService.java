package com.app.ContactManager.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.app.ContactManager.DTO.ContactInfoDto;
import com.app.ContactManager.Model.ContactInfo;
import com.app.ContactManager.Repository.ContactInfoRepository;

@Service
public class ContactInfoService {
	
	@Autowired
	private ContactInfoRepository contactInfoRepo;
	
	private final String uploadDir = "public/uploads/";

	public void saveContact(ContactInfoDto dto) throws IOException
	{
		ContactInfo contactInfo = new ContactInfo();
		//File Uploading
		String storageFileName = UUID.randomUUID()+"_"+ dto.getProfilePic().getOriginalFilename();
		
		String uploadDir = "public/uploads/";
		
		Path uploadPath = Paths.get(uploadDir);
		if(!Files.exists(uploadPath)) {
			Files.createDirectories(uploadPath);
		}
		
		try(InputStream inputStream = dto.getProfilePic().getInputStream())
		{
			Files.copy(inputStream, Paths.get(uploadDir+storageFileName), StandardCopyOption.REPLACE_EXISTING);
		}
		
		//DataBase Submission
		contactInfo.setName(dto.getName());
		contactInfo.setContactNo(dto.getContactNo());
		contactInfo.setEmail(dto.getEmail());
		contactInfo.setAddress(dto.getAddress());
		contactInfo.setProfilePic(storageFileName);
		contactInfo.setAddedDate(LocalDateTime.now());
		
		contactInfoRepo.save(contactInfo);
	}
	
	public void deleteContact(long id) throws IOException 
	{
		ContactInfo contact = contactInfoRepo.findById(id).orElseThrow(null);
		
		String uploadDir = "public/uploads/";
		
		if (contact.getProfilePic() != null && contact.getProfilePic().isEmpty()) 
		{
			Path filePath = Paths.get(uploadDir+contact.getProfilePic());
			Files.deleteIfExists(filePath);
			
		}
		contactInfoRepo.delete(contact);
		 
	}
	
	 public void updateContact(ContactInfo contact, MultipartFile profileImage) throws IOException
	 {
		ContactInfo existingContact = contactInfoRepo.findById(contact.getId()).orElseThrow();
	    // Delete Existing profile from source
		if (existingContact.getProfilePic()!=null && !existingContact.getProfilePic().isEmpty()) 
		{
			Path filePath = Paths.get(uploadDir+existingContact.getProfilePic());
			Files.deleteIfExists(filePath);
		}
		
		String storageFileName = UUID.randomUUID()+"_" +profileImage.getOriginalFilename();
		Files.copy(profileImage.getInputStream(), Paths.get(uploadDir+storageFileName), StandardCopyOption.REPLACE_EXISTING);
		
		existingContact.setName(contact.getName());
		existingContact.setContactNo(contact.getContactNo());
		existingContact.setEmail(contact.getEmail());
		existingContact.setAddress(contact.getAddress());
		existingContact.setName(contact.getName());
		existingContact.setProfilePic(storageFileName);
		
		contactInfoRepo.save(existingContact);
	 }
}
