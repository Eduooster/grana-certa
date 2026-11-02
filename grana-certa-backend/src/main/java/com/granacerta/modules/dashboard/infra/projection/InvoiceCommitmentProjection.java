package com.granacerta.modules.dashboard.infra.projection;

import java.math.BigDecimal;

public interface InvoiceCommitmentProjection {

    BigDecimal getTotalAmount();
}
