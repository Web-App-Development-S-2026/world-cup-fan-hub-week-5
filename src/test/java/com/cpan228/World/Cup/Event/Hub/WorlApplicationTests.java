package com.cpan228.World.Cup.Event.Hub;

import com.cpan228.World.Cup.Event.Hub.controllers.WatchEventController;
import com.cpan228.World.Cup.Event.Hub.service.MatchService;
import com.cpan228.World.Cup.Event.Hub.service.WatchEventService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.cpan228.World.Cup.Event.Hub.repository.WatchEventRepository;

class WorlApplicationTests {

    private MockMvc mockMvc;

    @Mock
    private WatchEventService watchEventService;

    @Mock
    private MatchService matchService;

    @Mock
    private WatchEventRepository watchEventRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        WatchEventController controller = new WatchEventController(watchEventService, matchService, watchEventRepository);
        
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        
        org.springframework.web.servlet.view.InternalResourceViewResolver viewResolver = 
                new org.springframework.web.servlet.view.InternalResourceViewResolver();
        viewResolver.setPrefix("/templates/");
        viewResolver.setSuffix(".html");
        
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setValidator(validator)
                .setViewResolvers(viewResolver)
                .build();
    }

    @Test
    void testCreateEventValidationErrors() throws Exception {
        mockMvc.perform(post("/create-event")
                .param("title", "")
                .param("venue", "")
                .param("capacity", "-5")
                .param("eventTime", "2020-01-01T12:00"))
                .andExpect(status().isOk())
                .andExpect(view().name("create-event"))
                .andExpect(model().attributeHasFieldErrors("watchEvent", "title"))
                .andExpect(model().attributeHasFieldErrors("watchEvent", "venue"))
                .andExpect(model().attributeHasFieldErrors("watchEvent", "capacity"))
                .andExpect(model().attributeHasFieldErrors("watchEvent", "eventTime"));
    }

    @Test
    void testCreateEventSuccess() throws Exception {
        mockMvc.perform(post("/create-event")
                .param("title", "Grand Finale Watch Party")
                .param("venue", "MetLife Stadium")
                .param("capacity", "100")
                .param("eventTime", "2026-08-15T18:00")
                .param("match.id", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/events"));
    }
}
