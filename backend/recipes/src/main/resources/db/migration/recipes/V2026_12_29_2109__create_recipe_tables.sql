-- Recipes of a household (be-recipes). The checks repeat the contract's limits as a safety net;
-- requests are validated by the contract's validator.
CREATE SCHEMA recipes;

CREATE TABLE recipes.recipes (
    id           uuid PRIMARY KEY,
    -- A household of the identity module. No foreign key: modules never reference each other's schema.
    household_id uuid NOT NULL,
    -- The Hungarian collation gives the order of the recipe collection.
    name         text COLLATE "hu-x-icu" NOT NULL CHECK (char_length(name) BETWEEN 1 AND 100),
    description  text NOT NULL CHECK (char_length(description) <= 5000),
    created_at   timestamptz NOT NULL,
    updated_at   timestamptz NOT NULL
);

CREATE INDEX recipes_household_id_idx ON recipes.recipes (household_id);

CREATE TABLE recipes.recipe_ingredients (
    recipe_id uuid NOT NULL REFERENCES recipes.recipes (id) ON DELETE CASCADE,
    -- The line's place in the recipe, from 0.
    position  integer NOT NULL CHECK (position >= 0),
    quantity  text NOT NULL CHECK (char_length(quantity) BETWEEN 1 AND 20),
    unit      text NOT NULL CHECK (unit IN (
        'GRAM', 'DECAGRAM', 'KILOGRAM', 'MILLILITER', 'DECILITER', 'LITER',
        'PIECE', 'TABLESPOON', 'TEASPOON', 'COFFEE_SPOON', 'PINCH'
    )),
    name      text NOT NULL CHECK (char_length(name) BETWEEN 1 AND 100),
    PRIMARY KEY (recipe_id, position)
);

CREATE TABLE recipes.recipe_categories (
    recipe_id uuid NOT NULL REFERENCES recipes.recipes (id) ON DELETE CASCADE,
    category  text NOT NULL CHECK (category IN (
        'VEGETABLE_STEW', 'MEAT', 'FISH', 'RICE', 'POTATO', 'PASTA'
    )),
    PRIMARY KEY (recipe_id, category)
);
