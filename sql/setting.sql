USE coffee_pos;
INSERT INTO pengaturan (nama_cafe, alamat_cafe, telepon_cafe, printer_name, tema, pajak_persen)
SELECT 'CoffeePOS Cafe', 'Jl. Kopi Nusantara No. 123', '021-12345678', '', 'Modern Coffee', 10.00
WHERE NOT EXISTS (SELECT 1 FROM pengaturan);
