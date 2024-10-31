/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDateTime;
import model.UserTO;

/**
 *
 * @author marcelovillalobos
 */
public class PasswordResetToken implements Serializable {

    private Long id;

    private String token;

    private UserTO user;

    private LocalDateTime expiryDate;
}
