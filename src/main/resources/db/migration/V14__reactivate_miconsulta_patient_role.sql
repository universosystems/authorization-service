UPDATE roles
SET id_status = (
        SELECT id
        FROM role_statuses
        WHERE UPPER(name) = 'ACTIVE'
    ),
    updated_at = CURRENT_TIMESTAMP,
    deleted_at = NULL,
    deleted_by = NULL
WHERE code = 'PACIENTE'
  AND id_app = (
      SELECT id
      FROM apps
      WHERE code = 'MI_CONSULTA'
  )
  AND EXISTS (
      SELECT 1
      FROM role_statuses
      WHERE UPPER(name) = 'ACTIVE'
  );
