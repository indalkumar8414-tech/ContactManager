package com.app.ContactManager.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.app.ContactManager.DTO.ContactInfoDto;
import com.app.ContactManager.Model.ContactInfo;
import com.app.ContactManager.Repository.ContactInfoRepository;
import com.app.ContactManager.Service.ContactInfoService;

@Controller
public class MainController {
	
	@Autowired
	private ContactInfoService contactInfoService;
	
	@Autowired
	private ContactInfoRepository contactInfoRepo;

	@GetMapping("/")
	public String ShowIndex(Model model) {
		
		List<ContactInfo>contactList = contactInfoRepo.findAll();
		System.out.println(contactList.size());
		model.addAttribute("contactList", contactList);
		return "index";
	}
	
	@GetMapping("/AddContact")
	public String ShowAddContact(Model model){
		model.addAttribute("dto", new ContactInfoDto());
		return"AddContact";
		
	}
	
	@PostMapping("/AddContact")
	public String AddContact(@ModelAttribute("dto") ContactInfoDto dto, RedirectAttributes attributes) {
		
		try {
			contactInfoService.saveContact(dto);
			
			attributes.addFlashAttribute("msg", "Contact Successfully Added");
			
		}catch(Exception e) {
			attributes.addFlashAttribute("msg", "Error : "+e.getMessage());
			
		}
		return "redirect:/AddContact";
	}
	@GetMapping("/Delete/{id}")
	public String DeleteContactInfo(@PathVariable long id)
	{
		try {
			contactInfoService.deleteContact(id);
		} catch (Exception e) {
			System.err.println("Error : " +e.getMessage());
		}
		
//		contactInfoRepo.deleteById(id);
		return "redirect:/" ;
	}
	
	@GetMapping("/EditContact")
	public String ShoeEditContact(@RequestParam("id") long id, Model model)
	{
		ContactInfo contact = contactInfoRepo.findById(id).orElseThrow(null);
		model.addAttribute("contact", contact);
		return "EditContact";
	}
	
	
	@PostMapping("/EditContact")
	public String EditContact(@ModelAttribute("contact") ContactInfo contactInfo, @RequestParam("profileImage") MultipartFile profileImage)
	{
		try {
			contactInfoService.updateContact(contactInfo, profileImage);
			System.err.println("Contact Successfully upload");
		} catch (Exception e) {
			System.err.println("Error : "+e.getMessage());
		}
		return "redirect:/";
	}
}
