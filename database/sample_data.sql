-- ---------------------------------------------------------------------------
-- Money Explorer - datos semilla (database/sample_data.sql)
-- Espejo exacto de com.kidslab.moneyexplorer.data.local.SeedData
-- Toda la economia es ficticia: ni dinero real, ni cuentas, ni pagos.
-- ---------------------------------------------------------------------------

-- Perfil unico del nino y monedero inicial
INSERT OR REPLACE INTO user_profile (id, name, avatarEmoji, experience, level, onboardingDone, createdAt)
VALUES (1, '', '🦊', 0, 1, 0, strftime('%s','now') * 1000);

INSERT OR REPLACE INTO wallet (id, availableCoins, savedCoins, totalEarned, totalSpent, totalSaved, lastAllowanceAt)
VALUES (1, 20, 0, 20, 0, 0, 0);

INSERT INTO transactions (type, amount, description, emoji, createdAt)
VALUES ('INCOME', 20, 'Monedas de bienvenida', '🎁', strftime('%s','now') * 1000);

-- Tienda simulada: 20 productos ficticios
INSERT INTO shop_items (name, emoji, price, category, reflection) VALUES
  ('Manzana', '🍎', 3, 'Comida', 'La comida sana casi siempre es una necesidad.'),
  ('Botella de agua', '💧', 4, 'Comida', 'El agua es una necesidad basica del cuerpo.'),
  ('Lapices de colores', '✏️', 6, 'Escuela', 'Los materiales del colegio ayudan a aprender.'),
  ('Cuaderno', '📓', 7, 'Escuela', 'Un cuaderno dura mucho tiempo: es una buena compra.'),
  ('Helado', '🍦', 8, 'Antojo', 'Un helado es un deseo. Se disfruta mas si lo planificas.'),
  ('Golosinas', '🍬', 8, 'Antojo', 'Las golosinas se acaban rapido y el dinero tambien.'),
  ('Palomitas', '🍿', 9, 'Antojo', 'Gastar poco de vez en cuando esta bien si has ahorrado.'),
  ('Calcetines', '🧦', 10, 'Ropa', 'La ropa basica suele ser una necesidad.'),
  ('Pelota', '⚽', 12, 'Juego', 'Jugar es importante: esta compra dura mucho.'),
  ('Libro de aventuras', '📚', 15, 'Escuela', 'Un libro te acompana muchas horas por poco precio.'),
  ('Gorra', '🧢', 16, 'Ropa', 'Piensa si ya tienes una parecida en casa.'),
  ('Puzzle', '🧩', 18, 'Juego', 'Comparar precios antes de comprar es de exploradores listos.'),
  ('Peluche', '🧸', 20, 'Juego', 'Un capricho grande tarda mas en ahorrarse.'),
  ('Entradas de cine ficticias', '🎫', 22, 'Ocio', 'Las experiencias tambien cuestan monedas.'),
  ('Mochila', '🎒', 25, 'Escuela', 'Una mochila buena dura varios cursos.'),
  ('Zapatillas', '👟', 30, 'Ropa', 'Las zapatillas son necesidad, pero el modelo caro es deseo.'),
  ('Juego de mesa', '🎲', 32, 'Juego', 'Compartir un juego con la familia vale mucho.'),
  ('Videojuego ficticio', '🎮', 40, 'Ocio', 'Antes de comprar, pregunta: lo usare muchos dias?'),
  ('Patines', '🛼', 55, 'Juego', 'Para esto conviene crear una meta de ahorro.'),
  ('Bicicleta', '🚲', 90, 'Juego', 'Las metas grandes se logran ahorrando poco a poco.');

-- Minijuego necesidad o deseo: 22 tarjetas
INSERT INTO quiz_questions (label, emoji, isNeed, explanation) VALUES
  ('Agua', '💧', 1, 'El agua es una necesidad: sin ella el cuerpo no funciona.'),
  ('Comida', '🍛', 1, 'Comer cada dia es una necesidad basica.'),
  ('Abrigo', '🧥', 1, 'El abrigo protege del frio: es una necesidad.'),
  ('Zapatillas', '👟', 1, 'Calzarse es una necesidad, aunque la marca sea un deseo.'),
  ('Medicinas', '💊', 1, 'Cuidar la salud es una necesidad.'),
  ('Cuaderno del colegio', '📓', 1, 'El material escolar es una necesidad para aprender.'),
  ('Casa', '🏠', 1, 'Tener donde vivir es una necesidad.'),
  ('Jabon', '🧼', 1, 'La higiene es una necesidad para estar sano.'),
  ('Luz de casa', '💡', 1, 'La electricidad basica es una necesidad del hogar.'),
  ('Transporte al colegio', '🚌', 1, 'Llegar al colegio es una necesidad.'),
  ('Fruta', '🍎', 1, 'Alimentarse bien es una necesidad.'),
  ('Juguete nuevo', '🧸', 0, 'Un juguete nuevo es un deseo: divierte, pero no es imprescindible.'),
  ('Golosinas', '🍬', 0, 'Las golosinas son un deseo.'),
  ('Consola', '🎮', 0, 'Una consola es un deseo, no una necesidad.'),
  ('Helado', '🍦', 0, 'El helado es un deseo delicioso.'),
  ('Peluche gigante', '🧸', 0, 'Es un deseo: conviene ahorrarlo antes de comprarlo.'),
  ('Videojuego ficticio', '💾', 0, 'Es un deseo. Puedes ponerlo como meta de ahorro.'),
  ('Gorra de moda', '🧢', 0, 'La moda suele ser un deseo.'),
  ('Entradas de cine', '🎫', 0, 'El ocio es un deseo que se disfruta mas si esta planificado.'),
  ('Patines', '🛼', 0, 'Son un deseo estupendo para una meta de ahorro.'),
  ('Refresco', '🥤', 0, 'Un refresco es un deseo; el agua es la necesidad.'),
  ('Mochila con luces', '✨', 0, 'La mochila es necesidad, los extras brillantes son deseo.');

-- Catalogo de insignias: 9
INSERT OR IGNORE INTO badges (code, name, description, emoji) VALUES
  ('PRIMER_AHORRO', 'Primer ahorro', 'Guardaste monedas por primera vez.', '🐷'),
  ('AHORRADOR_50', 'Ahorrador 50', 'Has ahorrado 50 monedas en total.', '🏦'),
  ('META_CUMPLIDA', 'Meta cumplida', 'Completaste una meta de ahorro.', '🎯'),
  ('PRESUPUESTO_PERFECTO', 'Presupuesto perfecto', 'Repartiste todas tus monedas en ahorrar, gastar y compartir.', '🧩'),
  ('DECISIONES_5', '5 decisiones correctas', 'Acertaste 5 tarjetas de necesidad o deseo.', '🧠'),
  ('DECISIONES_10', '10 decisiones correctas', 'Acertaste 10 tarjetas de necesidad o deseo.', '🌟'),
  ('SEMANA_RESPONSABLE', 'Semana responsable', 'Presupuesto hecho, ahorros guardados y decisiones acertadas.', '📅'),
  ('PRIMERA_COMPRA', 'Primera compra', 'Compraste tu primer producto en la tienda ficticia.', '🛒'),
  ('COMPRADOR_CONSCIENTE', 'Comprador consciente', 'Hiciste 5 compras pensando antes de gastar.', '🧐');
