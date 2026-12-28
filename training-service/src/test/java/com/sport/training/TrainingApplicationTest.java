package com.sport.training;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sport.training.domain.Seance;
import com.sport.training.domain.SeanceFactory;
import com.sport.training.domain.StatutSeance;
import com.sport.training.domain.TypeSeance;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TrainingApplicationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void devraitBloquerSeanceIntenseEnSurentrainement() {
        assertThatThrownBy(() -> SeanceFactory.creer("ath-1", TypeSeance.CARDIO, 45, 8, "SURENTRAINEMENT"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void devraitSupportCrudCompletEtTerminaisonSeance() throws Exception {
        Seance s = SeanceFactory.creer("ath-1", TypeSeance.CARDIO, 50, 8, "APTE");
        s.terminer();
        assertThat(s.getStatut()).isEqualTo(StatutSeance.TERMINEE);
        assertThat(s.getCharge()).isEqualTo(480.0);

        String created = mockMvc.perform(post("/api/seances")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"athleteId":"ath-1","type":"CARDIO","dureeMinutes":40,"intensite":7}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("PLANIFIEE"))
                .andReturn().getResponse().getContentAsString();

        long id = objectMapper.readTree(created).get("id").asLong();

        mockMvc.perform(get("/api/seances/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dureeMinutes").value(40));

        mockMvc.perform(put("/api/seances/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"MUSCULATION","dureeMinutes":55,"intensite":8}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("MUSCULATION"))
                .andExpect(jsonPath("$.dureeMinutes").value(55));

        mockMvc.perform(delete("/api/seances/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/seances/" + id))
                .andExpect(status().isNotFound());
    }
}
