USE empresa_db;

INSERT INTO domicilio_fiscal (calle, numero, ciudad, provincia, codigo_postal, pais)
VALUES ('Av. del Libertador', 1250, 'Vicente Lopez', 'Buenos Aires', '1638', 'Argentina');

INSERT INTO empresa (razon_social, cuit, actividad_principal, email, domicilio_fiscal_id)
VALUES ('Metalurgica Rio de la Plata S.A.', '30-71234567-1', 'Fabricacion de piezas metalicas', 'contacto@metalurgicarp.com.ar', 1);

INSERT INTO domicilio_fiscal (calle, numero, ciudad, provincia, codigo_postal, pais)
VALUES ('Av. Pellegrini', 980, 'Rosario', 'Santa Fe', '2000', 'Argentina');

INSERT INTO empresa (razon_social, cuit, actividad_principal, email, domicilio_fiscal_id)
VALUES ('Codigos del Sur SRL', '30-78965432-2', 'Desarrollo de software', 'info@codigosdelsur.com', 2);

INSERT INTO domicilio_fiscal (calle, numero, ciudad, provincia, codigo_postal, pais)
VALUES ('Belgrano', 450, 'Mendoza', 'Mendoza', '5500', 'Argentina');

INSERT INTO empresa (razon_social, cuit, actividad_principal, email, domicilio_fiscal_id)
VALUES ('Sabores Mendocinos SRL', '33-84561239-3', 'Elaboracion y venta de alimentos', 'ventas@saboresmendocinos.com.ar', 3);
