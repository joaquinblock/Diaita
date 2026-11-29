"""How many top sellers to take from each Jumbo category.

Daily foods ("cotidiano") weigh more than occasional treats ("ocasional"), see ADR 0003.
Category paths are Jumbo category tree ids: department/category[/subcategory].
The meal moments are a per-category default; the review can change them per product.
"""

DAILY = "cotidiano"
OCCASIONAL = "ocasional"
FITNESS = "fitness"

BREAKFAST = "desayuno"
LUNCH = "almuerzo"
DINNER = "cena"
AFTERNOON = "merienda"
SNACK = "snack"

CATEGORY_QUOTAS = [
    (DAILY, "Leches larga vida", "7/72/250", 10, (BREAKFAST, AFTERNOON,)),
    (DAILY, "Leches refrigeradas", "7/72/251", 8, (BREAKFAST, AFTERNOON,)),
    (DAILY, "Leches saborizadas", "7/72/252", 6, (BREAKFAST, AFTERNOON, SNACK,)),
    (DAILY, "Bebidas vegetales", "7/72/10013", 6, (BREAKFAST, AFTERNOON,)),
    (DAILY, "Leches en polvo", "1/21/160", 5, (BREAKFAST, AFTERNOON,)),
    (DAILY, "Yogures descremados", "7/77/264", 18, (BREAKFAST, AFTERNOON, SNACK,)),
    (DAILY, "Yogures enteros", "7/77/265", 14, (BREAKFAST, AFTERNOON, SNACK,)),
    (DAILY, "Quesos untables", "6/68/242", 12, (BREAKFAST, AFTERNOON, SNACK,)),
    (DAILY, "Queso muzzarella", "6/68/243", 5, (LUNCH, DINNER,)),
    (DAILY, "Quesos port salut y cremosos", "6/68/244", 8, (BREAKFAST, LUNCH, DINNER, AFTERNOON, SNACK,)),
    (DAILY, "Quesos semiblandos", "6/68/245", 6, (BREAKFAST, LUNCH, DINNER, AFTERNOON, SNACK,)),
    (DAILY, "Quesos duros", "6/68/246", 4, (LUNCH, DINNER, SNACK,)),
    (DAILY, "Quesos rallados", "6/68/248", 5, (LUNCH, DINNER,)),
    (DAILY, "Ricota", "6/68/263", 4, (BREAKFAST, LUNCH, DINNER, AFTERNOON,)),
    (DAILY, "Jamón cocido y crudo", "6/66/240", 12, (BREAKFAST, LUNCH, DINNER, AFTERNOON, SNACK,)),
    (DAILY, "Otros fiambres", "6/66/241", 10, (LUNCH, DINNER, AFTERNOON, SNACK,)),
    (DAILY, "Panificados envasados", "1/24", 20, (BREAKFAST, LUNCH, DINNER, AFTERNOON,)),
    (DAILY, "Panificados de panadería", "9/86/10054", 5, (BREAKFAST, LUNCH, DINNER, AFTERNOON,)),
    (DAILY, "Huevos", "3/51", 4, (BREAKFAST, LUNCH, DINNER,)),
    (DAILY, "Avenas y sémolas", "1/23/172", 8, (BREAKFAST, AFTERNOON,)),
    (DAILY, "Harinas", "1/23/171", 3, (LUNCH, DINNER,)),
    (DAILY, "Arroz y legumbres", "1/19", 12, (LUNCH, DINNER,)),
    (DAILY, "Pastas secas y salsas", "1/26", 14, (LUNCH, DINNER,)),
    (DAILY, "Conservas de pescado", "1/20/150", 10, (LUNCH, DINNER,)),
    (DAILY, "Conservas de verduras y legumbres", "1/20/152", 6, (LUNCH, DINNER,)),
    (DAILY, "Hamburguesas y milanesas", "8/80", 8, (LUNCH, DINNER,)),
    (DAILY, "Pollo y carnes congelados", "8/84", 5, (LUNCH, DINNER,)),
    (DAILY, "Vegetales congelados", "8/85", 4, (LUNCH, DINNER,)),
    (DAILY, "Cereales", "1/21/157", 12, (BREAKFAST, AFTERNOON, SNACK,)),
    (DAILY, "Mantecas y margarinas", "7/73", 5, (BREAKFAST, AFTERNOON,)),
    (DAILY, "Cremas", "7/70", 4, (LUNCH, DINNER,)),
    (DAILY, "Dulce de leche", "7/71", 5, (BREAKFAST, AFTERNOON,)),
    (DAILY, "Postres lácteos", "7/75", 5, (LUNCH, DINNER, SNACK,)),
    (DAILY, "Aceites y vinagres", "1/17", 5, (LUNCH, DINNER,)),
    (DAILY, "Frutas secas", "1/28/191", 6, (BREAKFAST, AFTERNOON, SNACK,)),
    (DAILY, "Maní", "1/28/192", 4, (SNACK,)),
    (DAILY, "Azúcar y edulcorantes", "1/21/153", 6, (BREAKFAST, AFTERNOON,)),
    (DAILY, "Mermeladas", "1/21/161", 5, (BREAKFAST, AFTERNOON,)),
    (DAILY, "Isotónicas", "2/42", 5, (SNACK,)),
    (DAILY, "Aguas", "2/32", 6, (LUNCH, DINNER, SNACK,)),
    (OCCASIONAL, "Cafés", "1/21/156", 10, (BREAKFAST, AFTERNOON,)),
    (OCCASIONAL, "Cacao y saborizantes", "1/21/155", 4, (BREAKFAST, AFTERNOON,)),
    (OCCASIONAL, "Yerbas", "1/21/164", 3, (BREAKFAST, AFTERNOON,)),
    (OCCASIONAL, "Galletitas dulces", "1/21/158", 16, (BREAKFAST, AFTERNOON, SNACK,)),
    (OCCASIONAL, "Galletitas saladas", "1/21/159", 10, (BREAKFAST, AFTERNOON, SNACK,)),
    (OCCASIONAL, "Bizcochuelos y budines", "1/21/154", 4, (BREAKFAST, AFTERNOON,)),
    (OCCASIONAL, "Gaseosas", "2/33", 16, (LUNCH, DINNER, SNACK,)),
    (OCCASIONAL, "Jugos", "2/34", 6, (BREAKFAST, LUNCH, DINNER, AFTERNOON,)),
    (OCCASIONAL, "Energizantes", "2/40", 3, (SNACK,)),
    (OCCASIONAL, "Cervezas", "2/38", 5, (LUNCH, DINNER,)),
    (OCCASIONAL, "Alfajores", "1/22/165", 16, (AFTERNOON, SNACK,)),
    (OCCASIONAL, "Chocolates", "1/22/169", 10, (SNACK,)),
    (OCCASIONAL, "Caramelos y chicles", "1/22/168", 5, (SNACK,)),
    (OCCASIONAL, "Bocaditos y postres", "1/22/166", 4, (SNACK,)),
    (OCCASIONAL, "Turrones y grageas", "1/22/170", 4, (SNACK,)),
    (OCCASIONAL, "Papas fritas", "1/28/196", 6, (SNACK,)),
    (OCCASIONAL, "Snacks", "1/28/198", 4, (SNACK,)),
    (OCCASIONAL, "Helados", "8/81", 5, (LUNCH, DINNER, SNACK,)),
    (OCCASIONAL, "Pizzas y empanadas congeladas", "8/78", 5, (LUNCH, DINNER,)),
    (OCCASIONAL, "Aderezos", "1/18", 6, (LUNCH, DINNER,)),
]

SEARCH_QUOTAS = [
    (FITNESS, "Con proteína", "proteina", 20, (BREAKFAST, AFTERNOON, SNACK,)),
    (FITNESS, "Barras de cereal", "barra cereal", 6, (BREAKFAST, AFTERNOON, SNACK,)),
    (FITNESS, "Sin azúcar agregada", "sin azucar", 8, (BREAKFAST, AFTERNOON, SNACK,)),
    (FITNESS, "Galletas de arroz", "galletas de arroz", 6, (BREAKFAST, AFTERNOON, SNACK,)),
    (FITNESS, "Pasta de maní", "pasta de mani", 5, (BREAKFAST, AFTERNOON, SNACK,)),
    (FITNESS, "Gelatina light", "gelatina light", 4, (SNACK,)),
    (FITNESS, "Whey", "whey", 4, (BREAKFAST, AFTERNOON, SNACK,)),
    (FITNESS, "Barras proteicas", "barra proteica", 6, (AFTERNOON, SNACK,)),
    (FITNESS, "Chocolate amargo", "chocolate amargo", 4, (SNACK,)),
    (FITNESS, "Granola", "granola", 5, (BREAKFAST, AFTERNOON,)),
    (FITNESS, "Claras de huevo", "claras", 3, (BREAKFAST, LUNCH, DINNER,)),
    (FITNESS, "Quesos light", "queso light", 6, (BREAKFAST, LUNCH, DINNER, AFTERNOON, SNACK,)),
    (FITNESS, "Pechuga de pavo", "pechuga de pavo", 4, (BREAKFAST, LUNCH, DINNER, AFTERNOON, SNACK,)),
    (FITNESS, "Tofu", "tofu", 3, (LUNCH, DINNER,)),
    (FITNESS, "Hummus", "hummus", 3, (LUNCH, DINNER, SNACK,)),
]
