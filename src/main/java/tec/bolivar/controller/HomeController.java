package tec.bolivar.controller;



import java.util.Date;
import java.util.LinkedList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import tec.bolivar.service.IClienteService;

@Controller
public class HomeController {
	

    
 

     
    
    @GetMapping("/index")
    public String inicio(Model model) {
        model.addAttribute("nombre", "VATOS"); 
        
        return "index"; 
    }
    
    
    @GetMapping("/Cliente")
    public String datosCliente(Model model) {
    	String nombre="Bolivar salgado";
    	String correo= "bolivarmorales2016@gmail.com";
    	double credito= 12000;
    	boolean vigente=true;
    	Date fechaActual= new Date();
    	
    	model.addAttribute("nom", nombre);
    	model.addAttribute("correo", correo);
    	model.addAttribute("credito", credito);
    	model.addAttribute("vigente", vigente);
    	model.addAttribute("fecha",fechaActual);
    			
    			return "Cliente";
    			
    }
    
    @GetMapping("/listaCli")
    public String mostrarListaClientes(Model model) {
    	List<String> listac=new LinkedList<String>();
    	
    	listac.add("Salgado Bolivar");
    	listac.add("jose pancho");
    	listac.add("papi hercules");
    	listac.add("Carlos Nava");
    	
    	model.addAttribute("cliente", listac);
    	
    	return "listaC";
    }
}
