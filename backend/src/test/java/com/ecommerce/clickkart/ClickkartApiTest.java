package com.ecommerce.clickkart;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** End-to-end API tests against the in-memory H2 database (no external services needed). */
@SpringBootTest(properties = {
        "app.seed.enabled=true",
        "app.admin.email=admin@test.dev",
        "app.admin.password=TestAdmin#2026",
        "app.jwt.secret=test-secret-test-secret-test-secret-1234"
})
@AutoConfigureMockMvc
class ClickkartApiTest {

    @Autowired
    MockMvc mvc;

    private String json(String body) {
        return body;
    }

    private String register(String email) throws Exception {
        String res = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(json("{\"name\":\"Test User\",\"email\":\"" + email + "\",\"password\":\"Password#123\"}")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(res, "$.token");
    }

    private String adminToken() throws Exception {
        String res = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@test.dev\",\"password\":\"TestAdmin#2026\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(res, "$.token");
    }

    @Test
    void catalogueIsPublicAndSeeded() throws Exception {
        mvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements", greaterThan(0)));
        mvc.perform(get("/api/categories")).andExpect(status().isOk());
    }

    @Test
    void cartAndOrdersRequireLogin() throws Exception {
        mvc.perform(get("/api/cart")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/orders")).andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@test.dev\",\"password\":\"not-the-password\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidRegistrationIsRejected() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"X\",\"email\":\"not-an-email\",\"password\":\"short\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void normalUserCannotManageCatalogue() throws Exception {
        String token = register("user-" + UUID.randomUUID() + "@test.dev");
        mvc.perform(post("/api/products").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Hack\",\"category\":\"Books\",\"price\":10,\"stock\":1}"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/stats").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void purchaseFlowUpdatesStockAndRestocksOnCancel() throws Exception {
        // admin creates a product: price 100, stock 5
        String admin = adminToken();
        String created = mvc.perform(post("/api/products").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Flow Test Item\",\"category\":\"Books\",\"price\":100,\"mrp\":150,\"stock\":5}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int productId = JsonPath.read(created, "$.id");

        // customer adds 2 to cart and checks out
        String user = register("buyer-" + UUID.randomUUID() + "@test.dev");
        String auth = "Bearer " + user;
        mvc.perform(post("/api/cart/items").header("Authorization", auth).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + productId + ",\"quantity\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.subtotal").value(200.0));

        String order = mvc.perform(post("/api/orders").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"shippingName\":\"Test User\",\"phone\":\"9876543210\","
                                + "\"address\":\"1 Test Street, Test City\",\"paymentMethod\":\"COD\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(240.0)) // 200 + 40 shipping (below 499)
                .andReturn().getResponse().getContentAsString();
        int orderId = JsonPath.read(order, "$.id");

        mvc.perform(get("/api/products/" + productId)).andExpect(jsonPath("$.stock").value(3));
        mvc.perform(get("/api/cart").header("Authorization", auth)).andExpect(jsonPath("$.items", hasSize(0)));

        // another user must not see this order
        String stranger = "Bearer " + register("other-" + UUID.randomUUID() + "@test.dev");
        mvc.perform(get("/api/orders/" + orderId).header("Authorization", stranger))
                .andExpect(status().isNotFound());

        // cancelling puts the stock back
        mvc.perform(post("/api/orders/" + orderId + "/cancel").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        mvc.perform(get("/api/products/" + productId)).andExpect(jsonPath("$.stock").value(5));
    }

    @Test
    void cannotBuyMoreThanStock() throws Exception {
        String admin = adminToken();
        String created = mvc.perform(post("/api/products").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Scarce Item\",\"category\":\"Toys\",\"price\":50,\"stock\":1}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int productId = JsonPath.read(created, "$.id");
        String auth = "Bearer " + register("greedy-" + UUID.randomUUID() + "@test.dev");
        mvc.perform(post("/api/cart/items").header("Authorization", auth).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + productId + ",\"quantity\":2}"))
                .andExpect(status().isBadRequest());
    }
}
