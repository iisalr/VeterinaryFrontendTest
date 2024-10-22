package model;

import java.io.Serializable;

/**
 *
 * @author Sebastian Velazquez Guillen
 */
public class UserTO implements Serializable{
    
    int idUser;
    String nameUser;
    String emailUser;
    String idDocumentUser;
    String phoneUser;
    DetailTO typeUser;
    String imageUser;
    String passwordUser;
    DetailTO statusUser;

    public UserTO() {
    }

    public UserTO(int idUser, String nameUser, String emailUser, String idDocumentUser, String phoneUser, DetailTO typeUserM, String imageUser, String passwordUser, DetailTO statusUser) {
        this.idUser = idUser;
        this.nameUser = nameUser;
        this.emailUser = emailUser;
        this.idDocumentUser = idDocumentUser;
        this.phoneUser = phoneUser;
        this.typeUser = typeUserM;
        this.imageUser = imageUser;
        this.passwordUser = passwordUser;
        this.statusUser = statusUser;
    }

    public UserTO(int idUser, String nameUser, String emailUser, String idDocumentUser, String phoneUser, DetailTO typeUser, String imageUser, DetailTO statusUser) {
        this.idUser = idUser;
        this.nameUser = nameUser;
        this.emailUser = emailUser;
        this.idDocumentUser = idDocumentUser;
        this.phoneUser = phoneUser;
        this.typeUser = typeUser;
        this.imageUser = imageUser;
        this.statusUser = statusUser;
    }

    public UserTO(String nameUser, String emailUser, String idDocumentUser, String phoneUser, String imageUser, String passwordUser) {
        this.nameUser = nameUser;
        this.emailUser = emailUser;
        this.idDocumentUser = idDocumentUser;
        this.phoneUser = phoneUser;
        this.imageUser = imageUser;
        this.passwordUser = passwordUser;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public String getNameUser() {
        return nameUser;
    }

    public void setNameUser(String nameUser) {
        this.nameUser = nameUser;
    }

    public String getEmailUser() {
        return emailUser;
    }

    public void setEmailUser(String emailUser) {
        this.emailUser = emailUser;
    }

    public String getIdDocumentUser() {
        return idDocumentUser;
    }

    public void setIdDocumentUser(String idDocumentUser) {
        this.idDocumentUser = idDocumentUser;
    }

    public String getPhoneUser() {
        return phoneUser;
    }

    public void setPhoneUser(String phoneUser) {
        this.phoneUser = phoneUser;
    }

    public DetailTO getTypeUser() {
        return typeUser;
    }

    public void setTypeUser(DetailTO typeUser) {
        this.typeUser = typeUser;
    }

    public String getImageUser() {
        return imageUser;
    }

    public void setImageUser(String imageUser) {
        this.imageUser = imageUser;
    }

    public String getPasswordUser() {
        return passwordUser;
    }

    public void setPasswordUser(String passwordUser) {
        this.passwordUser = passwordUser;
    }

    public DetailTO getStatusUser() {
        return statusUser;
    }

    public void setStatusUser(DetailTO statusUser) {
        this.statusUser = statusUser;
    }
    
}
