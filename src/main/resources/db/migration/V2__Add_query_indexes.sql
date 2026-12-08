-- Índices para consultas reais de verificação de unicidade de e-mail em client e provider.
-- users.email já possui índice B-tree implícito via constraint UNIQUE na V1.
-- service_offering(provider_id), booking(service_id) e booking(client_id) já possuem índices na V1.

CREATE INDEX IF NOT EXISTS idx_client_email ON client (email);
CREATE INDEX IF NOT EXISTS idx_provider_email ON provider (email);
