package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.ProductTO;
import model.Util;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Named
@ApplicationScoped
public class ProductService implements Serializable {

    private static final String BASEURL = "http://localhost:8080/VeterinaryBackendTest/api";
    private static final Logger LOGGER = Logger.getLogger(ProductService.class.getName());

    public List<ProductTO> administrationProduct(String searchParam, String statusParam,
            String stockParam, String typeParam) {
        List<ProductTO> productList = new ArrayList<>();
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
            }

            HttpEntity<?> request = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();

            String url = String.format("%s/products/productsBySearchAdmin?searchParam=%s&statusParam=%s&stockParam=%s&typeParam=%s",
                    BASEURL, searchParam, statusParam, stockParam, typeParam);

            ResponseEntity<List<ProductTO>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<List<ProductTO>>() {
            }
            );

            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                return response.getBody();
            }

        } catch (RestClientException e) {
            LOGGER.log(Level.SEVERE, "Error al obtener productos del servidor", e);
        }
        return productList;
    }

    public List<ProductTO> clientProducts(String searchParam, String foodTypeParam, String medicalTypeParam,
            String suppliesTypeParam, String orderByParam) {
        List<ProductTO> productList = new ArrayList<>();
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Obtener el token de autenticación
            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
            }

            // Crear la entidad de la solicitud con los encabezados
            HttpEntity<?> request = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();

            // Definir la URL de la solicitud, añadiendo los parámetros
            String url = String.format("%s/products/productsBySearchClient?searchParam=%s&foodTypeParam=%s&medicalTypeParam=%s&suppliesTypeParam=%s&orderByParam=%s",
                    BASEURL, searchParam, foodTypeParam, medicalTypeParam, suppliesTypeParam, orderByParam);

            // Hacer la solicitud HTTP GET
            ResponseEntity<List<ProductTO>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<List<ProductTO>>() {
            }
            );

            // Validar el estado de respuesta y retornar la lista de productos si es exitoso
            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                return response.getBody();
            }

        } catch (RestClientException e) {
            LOGGER.log(Level.SEVERE, "Error al obtener productos para el cliente desde el servidor", e);
        }
        return productList;
    }

    public ProductTO updateProduct(ProductTO product) {
        ProductTO prodcutUpdated = null;
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
            }

            HttpEntity<ProductTO> request = new HttpEntity<>(product, headers);
            RestTemplate restTemplate = new RestTemplate();

            String url = String.format("%s/products/updateProduct",
                    BASEURL);

            ResponseEntity<ProductTO> response = restTemplate.exchange(
                    url,
                    HttpMethod.PUT,
                    request,
                    new ParameterizedTypeReference<ProductTO>() {
            }
            );

            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                return response.getBody();
            }

        } catch (RestClientException e) {
            LOGGER.log(Level.SEVERE, "Error al obtener el productos del servidor", e);
        }
        return prodcutUpdated;
    }

    public ProductTO createProduct(ProductTO product) {
        ProductTO prodcutUpdated = null;
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
            }

            HttpEntity<ProductTO> request = new HttpEntity<>(product, headers);
            RestTemplate restTemplate = new RestTemplate();

            String url = String.format("%s/products/createProduct",
                    BASEURL);

            ResponseEntity<ProductTO> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    new ParameterizedTypeReference<ProductTO>() {
            }
            );

            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                return response.getBody();
            }

        } catch (RestClientException e) {
            LOGGER.log(Level.SEVERE, "Error al obtener el producto del servidor", e);
        }
        return prodcutUpdated;
    }

    public ProductTO getProductById(int productId) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String authenticationToken = getAuthenticationToken();
            if (authenticationToken != null) {
                headers.set("Authorization", "Bearer " + authenticationToken);
            }
            HttpEntity request = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();

            String url = String.format("%s/products/productById?idParam=%d", BASEURL, productId);

            ResponseEntity<ProductTO> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<ProductTO>() {
            }
            );
            if (Util.validateHttpStatus(response.getStatusCodeValue())) {
                ProductTO product = response.getBody();
                if (product != null) {
                    LOGGER.log(Level.INFO, "Producto encontrado: {0} con ID: {1}", new Object[]{product.getNameProduct(), product.getIdProduct()});
                    return product;
                } else {
                    LOGGER.warning("La respuesta del servidor es exitosa pero el producto es null");
                }
            } else {
                LOGGER.log(Level.WARNING, "Error en la respuesta del servidor: {0}", response.getStatusCodeValue());
            }
        } catch (RestClientException e) {
            LOGGER.log(Level.SEVERE, "Error al obtener el producto con ID: " + productId + ". Error: " + e.getMessage(), e);
        }
        return null;
    }

    private String getAuthenticationToken() {
        try {
            FacesContext context = FacesContext.getCurrentInstance();
            if (context != null) {
                HttpSession session = (HttpSession) context.getExternalContext().getSession(false);
                if (session != null) {
                    return (String) session.getAttribute("authToken");
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error al obtener el token de autenticación", e);
        }
        return null;
    }
}
