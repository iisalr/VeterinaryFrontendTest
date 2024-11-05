/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 *
 * @author isalo
 */
@Controller
public class ShoppingCartController {
     
    @GetMapping("/catalog")
    public String showCatalog() {
        return "catalog";
    }
    
    @GetMapping("/shoppingCart")
    public String showShoppingCart() {
        return "shoppingCart";
    }
    
    @GetMapping("/")
    public String home() {
        return "redirect:/catalog";
    }
}
