package com.ticketpass.ticketpass_api.enums;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.assertThat;

 class EventStatusTest {

     @ParameterizedTest
     @CsvSource({
             "DRAFT,DRAFT,false", "DRAFT,PUBLISHED,true",
             "DRAFT,CANCELLED,true", "DRAFT,ENDED,false",
             "PUBLISHED,DRAFT,false", "PUBLISHED,PUBLISHED,false",
             "PUBLISHED,CANCELLED,true", "PUBLISHED,ENDED,true",
             "CANCELLED,DRAFT,false", "CANCELLED,PUBLISHED,false",
             "CANCELLED,CANCELLED,false", "CANCELLED,ENDED,false",
             "ENDED,DRAFT,false", "ENDED,PUBLISHED,false",
             "ENDED,CANCELLED,false", "ENDED,ENDED,false"
     })
     void transitionsFollowTheStateMachine(EventStatus from, EventStatus to, boolean allowed) {
         assertThat(from.canTransitionTo(to)).isEqualTo(allowed);
     }
}
