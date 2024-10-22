
package model;

import java.io.Serializable;

/**
 *
 * @author Sebastian Velazquez Guillen
 */
public class MasterTO implements Serializable{
    
    private int idMaster;
    private String codeMaster;
    private String descriptionMaster;

    public MasterTO() {
    }

    public MasterTO(int idMaster, String codeMaster, String descriptionMaster) {
        this.idMaster = idMaster;
        this.codeMaster = codeMaster;
        this.descriptionMaster = descriptionMaster;
    }

    public int getIdMaster() {
        return idMaster;
    }

    public void setIdMaster(int idMaster) {
        this.idMaster = idMaster;
    }

    public String getCodeMaster() {
        return codeMaster;
    }

    public void setCodeMaster(String codeMaster) {
        this.codeMaster = codeMaster;
    }

    public String getDescriptionMaster() {
        return descriptionMaster;
    }

    public void setDescriptionMaster(String descriptionMaster) {
        this.descriptionMaster = descriptionMaster;
    }
}
