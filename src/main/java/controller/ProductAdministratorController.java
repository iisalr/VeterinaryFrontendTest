package controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.ServletContext;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.DetailTO;
import model.ProductTO;
import org.primefaces.PrimeFaces;
import org.primefaces.model.file.UploadedFile;
import org.springframework.util.StringUtils;
import service.DetailService;
import service.ProductService;

@Named("productAdministratorController")
@ViewScoped
public class ProductAdministratorController implements Serializable {

    private static final Logger logger = Logger.getLogger(ProductAdministratorController.class.getName());
    private static final int MAX_DESCRIPTION_LENGTH = 80;

    @Inject
    private ProductService productService;
    @Inject
    private DetailService detailService;
    private List<ProductTO> productList;
    private List<DetailTO> typeProductList;
    private List<DetailTO> statusProductList;
    private List<DetailTO> stockStatusProductList;
    private UploadedFile uploadedFile;
    private ProductTO newProduct;
    private ProductTO selectedProduct;
    private ProductTO switchStatusProduct;
    private String productTypeCreate;
    private String search;
    private String searchParam;
    private String statusParam;
    private String stockParam;
    private String typeParam;

    @PostConstruct
    public void init() {
        productList = new ArrayList<>();
        newProduct = new ProductTO();
        selectedProduct = null;
        switchStatusProduct = new ProductTO();
        productTypeCreate = "";
        search = "";
        searchParam = "EMPTY";
        statusParam = "EMPTY";
        stockParam = "EMPTY";
        typeParam = "EMPTY";
        uploadedFile = null;
    }

    public void onViewLoad() {
        try {
            if (productList.isEmpty()) {
                updateProductData();
                getAllStatus();
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al cargar los productos", e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Aviso", "No se pudieron cargar los productos"));
        }
    }

    public void updateProductData() {
        try {
            if (search != null && !search.isEmpty()) {
                searchParam = search;
            } else {
                searchParam = "EMPTY";
            }

            List<ProductTO> results = productService.administrationProduct(
                    searchParam, statusParam, stockParam, typeParam);
            if (results != null) {
                this.productList = results;
            } else {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, "Aviso", "No se encontraron productos"));
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error getting product data", e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Error al buscar los productos"));
        }
    }

    public void saveProduct() {
    try {
        if (uploadedFile == null || uploadedFile.getContent().length == 0) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Debe seleccionar una imagen"));
            return;
        }

        // validación de descripción
        if (newProduct.getDescriptionProduct() == null || 
            newProduct.getDescriptionProduct().length() > 80 || 
            newProduct.getDescriptionProduct().trim().isEmpty()) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", 
                    "La descripción no puede estar vacía ni exceder los 80 caracteres"));
            return;
        }

        if (newProduct.getPriceProduct() <= 0) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "El precio debe ser mayor a 0"));
            return;
        }

        if (newProduct.getStockProduct() < 0) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Las existencias no pueden ser negativas"));
            return;
        }

        if (newProduct.getSizeProduct() <= 0) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "El tamaño debe ser mayor a 0"));
            return;
        }

        if (!StringUtils.hasText(productTypeCreate)) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "El texto no puede estar vacío"));
            return;
        }
        DetailTO typeProduct = this.detailService.detailByCode(productTypeCreate);
        this.newProduct.setTypeProduct(typeProduct);
        ServletContext servletContext = (ServletContext) FacesContext.getCurrentInstance()
                .getExternalContext().getContext();
        String imagesPath = servletContext.getRealPath("/resources/demo/images");
        File directory = new File(imagesPath);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        String fileName = System.currentTimeMillis() + "_"
                + uploadedFile.getFileName().replaceAll("\\s+", "_");
        File file = new File(imagesPath + File.separator + fileName);
        try ( InputStream input = uploadedFile.getInputStream();  
              FileOutputStream output = new FileOutputStream(file)) {

            byte[] buffer = new byte[1024];
            int length;
            while ((length = input.read(buffer)) > 0) {
                output.write(buffer, 0, length);
            }
            newProduct.setImageProduct("/images/" + fileName);
            productService.createProduct(newProduct);
            PrimeFaces.current().ajax().update("form");
            PrimeFaces.current().ajax().update("addProductForm");
            updateProductData();
            newProduct = new ProductTO();
            uploadedFile = null;

            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Producto guardado correctamente"));
        }

    } catch (Exception e) {
        logger.log(Level.SEVERE, "Error al guardar el producto", e);
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo guardar el producto"));
    }
}

public void updateProduct() {
    try {
        // validación de descripción
        if (selectedProduct.getDescriptionProduct() == null || 
            selectedProduct.getDescriptionProduct().length() > 80 || 
            selectedProduct.getDescriptionProduct().trim().isEmpty()) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", 
                    "La descripción no puede estar vacía ni exceder los 80 caracteres"));
            return;
        }

        if (selectedProduct.getPriceProduct() <= 0) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "El precio debe ser mayor a 0"));
            return;
        }

        if (selectedProduct.getStockProduct() < 0) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Las existencias no pueden ser negativas"));
            return;
        }

        if (selectedProduct.getSizeProduct() <= 0) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "El tamaño debe ser mayor a 0"));
            return;
        }

        if (!StringUtils.hasText(selectedProduct.getTypeProduct().getCodeDetail())) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "El texto no puede estar vacío"));
            return;
        }
        DetailTO typeProduct = this.detailService.detailByCode(selectedProduct.getTypeProduct().getCodeDetail());
        this.selectedProduct.setTypeProduct(typeProduct);
        ServletContext servletContext = (ServletContext) FacesContext.getCurrentInstance()
                .getExternalContext().getContext();
        String imagesPath = servletContext.getRealPath("/resources/demo/images");
        File directory = new File(imagesPath);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        if (uploadedFile != null) {
            String fileName = System.currentTimeMillis() + "_"
                    + uploadedFile.getFileName().replaceAll("\\s+", "_");
            File file = new File(imagesPath + File.separator + fileName);
            try ( InputStream input = uploadedFile.getInputStream();  
                  FileOutputStream output = new FileOutputStream(file)) {

                byte[] buffer = new byte[1024];
                int length;
                while ((length = input.read(buffer)) > 0) {
                    output.write(buffer, 0, length);
                }
                selectedProduct.setImageProduct("/images/" + fileName);
            }
        }
        
        productService.updateProduct(selectedProduct);
        PrimeFaces.current().ajax().update("form");
        PrimeFaces.current().ajax().update("updateProductForm");
        updateProductData();
        selectedProduct = null;
        uploadedFile = null;

        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Producto guardado correctamente"));

    } catch (Exception e) {
        logger.log(Level.SEVERE, "Error al guardar el producto", e);
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo guardar el producto"));
    }
}

    public void getAllStatus() {
        try {
            List<DetailTO> typeProductList = detailService.detailsByMaster("TYPE_PRODUCT");
            List<DetailTO> statusProductList = detailService.detailsByMaster("STATUS_PRODUCT");
            List<DetailTO> stockStatusProductList = detailService.detailsByMaster("STOCK_PRODUCT");

            if (typeProductList != null && statusProductList != null && stockStatusProductList != null) {
                this.typeProductList = typeProductList;
                this.statusProductList = statusProductList;
                this.stockStatusProductList = stockStatusProductList;
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Información", "No se encontraron detalles de productos para cargar."));
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al obtener el estado de los productos", e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Ocurrió un error al intentar cargar los detalles de productos. Inténtelo de nuevo."));
        }
    }

    public void switchStock(String param) {
        try {
            if (switchStatusProduct == null) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, "Advertencia", "No se ha seleccionado un producto."));
                return;
            }

            if (param == null || param.isEmpty()) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, "Advertencia", "El parámetro de estado de stock es inválido."));
                return;
            }

            switch (param) {
                case "ACTIVE":
                    switchStatusProduct.setStockStatusProduct(detailService.detailByCode("IN_STOCK_PRODUCT"));
                    break;
                case "INACTIVE":
                    switchStatusProduct.setStockStatusProduct(detailService.detailByCode("NOT_IN_STOCK_PRODUCT"));
                    break;
                default:
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, "Advertencia", "El estado de stock especificado no es válido."));
                    return;
            }

            productService.updateProduct(switchStatusProduct);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Estado de stock actualizado correctamente."));

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al actualizar el estado de stock", e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo actualizar el estado de stock."));
        }
    }

    public void switchStatus(String param) {
        try {
            if (switchStatusProduct == null) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, "Advertencia", "No se ha seleccionado un producto."));
                return;
            }

            if (param == null || param.isEmpty()) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, "Advertencia", "El parámetro de estado es inválido."));
                return;
            }

            switch (param) {
                case "ACTIVE":
                    switchStatusProduct.setStatusProduct(detailService.detailByCode("ACTIVED_PRODUCT"));
                    break;
                case "INACTIVE":
                    switchStatusProduct.setStatusProduct(detailService.detailByCode("INACTIVED_PRODUCT"));
                    break;
                default:
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, "Advertencia", "El estado especificado no es válido."));
                    return;
            }

            productService.updateProduct(switchStatusProduct);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Estado del producto actualizado correctamente."));

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al actualizar el estado del producto", e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo actualizar el estado del producto."));
        }
    }
    
    public void clearFilters() {
    this.search = "";
    this.searchParam = "EMPTY";
    this.statusParam = "EMPTY";
    this.stockParam = "EMPTY";
    this.typeParam = "EMPTY";
    
    updateProductData();
    
    FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Filtros limpiados correctamente"));
}

    public boolean productStatus(ProductTO product) {
        return product.getStatusProduct().getCodeDetail().equals("ACTIVED_PRODUCT");
    }

    public boolean productStock(ProductTO product) {
        return product.getStockStatusProduct().getCodeDetail().equals("IN_STOCK_PRODUCT");
    }

    public ProductService getProductService() {
        return productService;
    }

    public void setProductService(ProductService productService) {
        this.productService = productService;
    }

    public List<ProductTO> getProductList() {
        return productList;
    }

    public void setProductList(List<ProductTO> productList) {
        this.productList = productList;
    }

    public String getSearch() {
        return search;
    }

    public void setSearch(String search) {
        this.search = search;
    }

    public String getSearchParam() {
        return searchParam;
    }

    public void setSearchParam(String searchParam) {
        this.searchParam = searchParam;
    }

    public String getStatusParam() {
        return statusParam;
    }

    public void setStatusParam(String statusParam) {
        this.statusParam = statusParam;
    }

    public String getStockParam() {
        return stockParam;
    }

    public void setStockParam(String stockParam) {
        this.stockParam = stockParam;
    }

    public String getTypeParam() {
        return typeParam;
    }

    public void setTypeParam(String typeParam) {
        this.typeParam = typeParam;
    }

    public ProductTO getNewProduct() {
        return newProduct;
    }

    public void setNewProduct(ProductTO newProduct) {
        this.newProduct = newProduct;
    }

    public ProductTO getSelectedProduct() {
        return selectedProduct;
    }

    public void setSelectedProduct(ProductTO selectedProduct) {
        this.selectedProduct = selectedProduct;
    }

    public List<DetailTO> getTypeProductList() {
        return typeProductList;
    }

    public void setTypeProductList(List<DetailTO> typeProductList) {
        this.typeProductList = typeProductList;
    }

    public List<DetailTO> getStatusProductList() {
        return statusProductList;
    }

    public void setStatusProductList(List<DetailTO> statusProductList) {
        this.statusProductList = statusProductList;
    }

    public List<DetailTO> getStockStatusProductList() {
        return stockStatusProductList;
    }

    public void setStockStatusProductList(List<DetailTO> stockStatusProductList) {
        this.stockStatusProductList = stockStatusProductList;
    }

    public DetailService getDetailService() {
        return detailService;
    }

    public void setDetailService(DetailService detailService) {
        this.detailService = detailService;
    }

    public ProductTO getSwitchStatusProduct() {
        return switchStatusProduct;
    }

    public void setSwitchStatusProduct(ProductTO switchStatusProduct) {
        this.switchStatusProduct = switchStatusProduct;
    }

    public UploadedFile getUploadedFile() {
        return uploadedFile;
    }

    public void setUploadedFile(UploadedFile uploadedFile) {
        this.uploadedFile = uploadedFile;
    }

    public String getProductTypeCreate() {
        return productTypeCreate;
    }

    public void setProductTypeCreate(String productTypeCreate) {
        this.productTypeCreate = productTypeCreate;
    }

}