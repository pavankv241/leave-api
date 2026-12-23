package com.pavan.leave;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class LeaveApiTest {
    @Autowired MockMvc mvc;

    private ResultActions create(long employee, String start, String end) throws Exception {
        String body = """
            {"employeeId":%d,"startDate":"%s","endDate":"%s","reason":"Family event"}
            """.formatted(employee, start, end);
        return mvc.perform(post("/api/leaves").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void createsAndApprovesOnce() throws Exception {
        String json = create(1, "2027-01-10", "2027-01-12")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(json, "$.id");
        mvc.perform(patch("/api/leaves/{id}/approve", id)).andExpect(jsonPath("$.status").value("APPROVED"));
        mvc.perform(patch("/api/leaves/{id}/reject", id)).andExpect(status().isConflict());
    }

    @Test
    void rejectsOverlappingDates() throws Exception {
        create(2, "2027-02-01", "2027-02-05").andExpect(status().isCreated());
        create(2, "2027-02-05", "2027-02-07").andExpect(status().isConflict());
    }

    @Test
    void rejectsBadInput() throws Exception {
        create(3, "2027-03-05", "2027-03-01").andExpect(status().isBadRequest());
        mvc.perform(post("/api/leaves").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsNotFound() throws Exception {
        mvc.perform(get("/api/leaves/999999")).andExpect(status().isNotFound());
    }
}
