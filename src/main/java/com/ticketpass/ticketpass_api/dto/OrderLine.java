package com.ticketpass.ticketpass_api.dto;

import java.util.UUID;

public record OrderLine(UUID ticketTypeId,
                        int quantity,
                        long unitPricePesewas,
                        long lineTotalPesewas) {
}
