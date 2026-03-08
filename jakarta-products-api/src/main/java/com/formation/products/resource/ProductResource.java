package com.formation.products.resource;

import com.formation.products.model.Product;
import com.formation.products.service.ProductService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.net.URI;
import java.util.List;

@Path("/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductResource {

    @Inject
    private ProductService productService;

    @Context
    private UriInfo uriInfo;

    @GET
    public Response getAll(@QueryParam("category") String category) {
        List<Product> products;
        if (category != null && !category.isEmpty()) {
            products = productService.getProductsByCategory(category);
        } else {
            products = productService.getAllProducts();
        }
        return Response.ok(products).build();
    }

    @GET
    @Path("/{id}")
    public Response getOne(@PathParam("id") String id) {
        return productService.getProduct(id)
                .map(product -> Response.ok(product).build())
                .orElse(Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorMessage("Produit non trouvé"))
                        .build());
    }

    @POST
    public Response create(Product product) {
        Product created = productService.createProduct(product);
        URI location = uriInfo.getAbsolutePathBuilder()
                .path(created.getId())
                .build();
        return Response.created(location).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") String id, Product product) {
        try {
            Product updated = productService.updateProduct(id, product);
            return Response.ok(updated).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErrorMessage("Produit non trouvé"))
                    .build();
        }
    }

    @PATCH
    @Path("/{id}/stock")
    public Response adjustStock(@PathParam("id") String id, @QueryParam("quantity") @DefaultValue("0") int quantity) {
        try {
            productService.updateStock(id, quantity);
            return productService.getProduct(id)
                    .map(product -> Response.ok(product).build())
                    .orElse(Response.status(Response.Status.NOT_FOUND)
                            .entity(new ErrorMessage("Produit non trouvé"))
                            .build());
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErrorMessage("Produit non trouvé"))
                    .build();
        }
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") String id) {
        productService.deleteProduct(id);
        return Response.noContent().build();
    }

    public static class ErrorMessage {
        private String message;

        public ErrorMessage() {
        }

        public ErrorMessage(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}
