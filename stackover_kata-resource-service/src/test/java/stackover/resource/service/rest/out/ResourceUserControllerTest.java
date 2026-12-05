package stackover.resource.service.rest.out;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import stackover.resource.service.SpringSimpleContextTest;
import stackover.resource.service.feign.AuthServiceClient;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@AutoConfigureMockMvc
class ResourceUserControllerTest extends SpringSimpleContextTest {

    @MockBean
    private AuthServiceClient authServiceClient;

    @Test
    @Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD,
            value = "/scripts/out/ResourceUserControllerTest/getUserDtoByUserId/BeforeTest.sql")
    @Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD,
            value = "/scripts/out/ResourceUserControllerTest/getUserDtoByUserId/AfterTest.sql")
    void getUserDtoByUserIdSuccessTest() throws Exception {
        Mockito.when(authServiceClient.isAccountExist(100L)).thenReturn(true);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/user/100"))
                .andDo(print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(100))
                .andExpect(MockMvcResultMatchers.jsonPath("$.fullName").value("Test Full Name"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.city").value("Moscow"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.linkImage").value("https://example.com/image.jpg"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.reputation").value(75))
                .andExpect(MockMvcResultMatchers.jsonPath("$.votes").value(3));
    }

    @Test
    @Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD,
            value = "/scripts/out/ResourceUserControllerTest/getUserDtoByUserId/BeforeTest.sql")
    @Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD,
            value = "/scripts/out/ResourceUserControllerTest/getUserDtoByUserId/AfterTest.sql")
    void getUserDtoByUserIdNotFoundTest() throws Exception {
        Mockito.when(authServiceClient.isAccountExist(999L)).thenReturn(false);


        mockMvc.perform(MockMvcRequestBuilders.get("/api/user/999"))
                .andDo(print())
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }
}
