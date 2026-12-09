-- Compatível com H2 e PostgreSQL: o mesmo script vale para os perfis padrão, arquivo e postgres
CREATE TABLE tab_pagamento (
    id                 VARCHAR(36)    NOT NULL,
    cartao             VARCHAR(19)    NOT NULL,
    valor              NUMERIC(15, 2) NOT NULL,
    data_hora          TIMESTAMP      NOT NULL,
    estabelecimento    VARCHAR(100)   NOT NULL,
    nsu                VARCHAR(10)    NOT NULL,
    codigo_autorizacao VARCHAR(9),
    status             VARCHAR(10)    NOT NULL,
    tipo               VARCHAR(20)    NOT NULL,
    parcelas           INTEGER        NOT NULL,
    registro           TIMESTAMP      NOT NULL,
    estorno            TIMESTAMP,
    versao             BIGINT         NOT NULL,
    CONSTRAINT pk_pagamento PRIMARY KEY (id),
    CONSTRAINT ck_pagamento_status CHECK (status IN ('AUTORIZADO', 'NEGADO', 'CANCELADO')),
    CONSTRAINT ck_pagamento_tipo CHECK (tipo IN ('AVISTA', 'PARCELADO_LOJA', 'PARCELADO_EMISSOR')),
    CONSTRAINT ck_pagamento_valor CHECK (valor > 0)
);

CREATE INDEX idx_pagamento_registro ON tab_pagamento (registro);
