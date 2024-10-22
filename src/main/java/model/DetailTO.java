
package model;

import java.io.Serializable;

/**
 *
 * @author Sebastian Velazquez Guillen
 */
public class DetailTO implements Serializable{
    
    private int idDetail;
    private String codeDetail;
    private String descriptionDetail;
    private MasterTO masterDetail;

    public DetailTO() {
    }

    public DetailTO(int idDetail, String codeDetail, String descriptionDetail, MasterTO masterDetail) {
        this.idDetail = idDetail;
        this.codeDetail = codeDetail;
        this.descriptionDetail = descriptionDetail;
        this.masterDetail = masterDetail;
    }

    public int getIdDetail() {
        return idDetail;
    }

    public void setIdDetail(int idDetail) {
        this.idDetail = idDetail;
    }

    public String getCodeDetail() {
        return codeDetail;
    }

    public void setCodeDetail(String codeDetail) {
        this.codeDetail = codeDetail;
    }

    public String getDescriptionDetail() {
        return descriptionDetail;
    }

    public void setDescriptionDetail(String descriptionDetail) {
        this.descriptionDetail = descriptionDetail;
    }

    public MasterTO getMasterDetail() {
        return masterDetail;
    }

    public void setMasterDetail(MasterTO masterDetail) {
        this.masterDetail = masterDetail;
    }
}
