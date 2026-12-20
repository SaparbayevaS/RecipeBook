
package com.example.recipebook.data

import com.example.recipebook.domain.model.SushiRecipe

object SushiData {

    val recipes = listOf(

        // COLD ROLLS

        SushiRecipe(
            id = 1,
            name = "Philadelphia Roll",
            category = "Cold Rolls",
            cookingTime = "35 min",
            description = "A classic sushi roll filled with salmon, cream cheese and fresh cucumber.",
            imageUrl = "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=900",
            ingredients = listOf(
                "200 g sushi rice",
                "2 nori sheets",
                "120 g fresh sushi-grade salmon",
                "80 g cream cheese",
                "1/2 cucumber",
                "2 tbsp rice vinegar",
                "1 tsp sugar",
                "1/2 tsp salt",
                "Soy sauce"
            ),
            instructions = listOf(
                "Rinse sushi rice several times until the water becomes almost clear.",
                "Cook the rice according to the package instructions.",
                "Mix rice vinegar, sugar and salt, then gently combine with the warm rice.",
                "Let the rice cool to room temperature.",
                "Cut salmon, cucumber and cream cheese into long strips.",
                "Place a nori sheet on a bamboo mat and spread rice evenly over it.",
                "Turn the nori over so the rice faces down.",
                "Place salmon, cream cheese and cucumber in the center.",
                "Roll tightly using the bamboo mat.",
                "Cut into 6–8 pieces with a wet sharp knife and serve with soy sauce."
            )
        ),

        SushiRecipe(
            id = 2,
            name = "California Roll",
            category = "Cold Rolls",
            cookingTime = "35 min",
            description = "A popular inside-out roll with crab sticks, avocado, cucumber and sesame.",
            imageUrl = "https://images.unsplash.com/photo-1553621042-f6e147245754?w=900",
            ingredients = listOf(
                "200 g sushi rice",
                "2 nori sheets",
                "100 g crab sticks",
                "1/2 ripe avocado",
                "1/2 cucumber",
                "2 tbsp mayonnaise",
                "2 tbsp sesame seeds",
                "2 tbsp rice vinegar",
                "Soy sauce"
            ),
            instructions = listOf(
                "Rinse and cook the sushi rice.",
                "Season the warm rice with rice vinegar and let it cool.",
                "Cut crab sticks, avocado and cucumber into thin strips.",
                "Cover a bamboo mat with plastic wrap.",
                "Place nori on the mat and spread rice evenly over it.",
                "Turn the nori over so the rice faces down.",
                "Arrange crab sticks, avocado and cucumber in the center.",
                "Add a small amount of mayonnaise.",
                "Roll tightly and cover the outside with sesame seeds.",
                "Cut into equal pieces and serve with soy sauce."
            )
        ),

        SushiRecipe(
            id = 3,
            name = "Spicy Tuna Roll",
            category = "Cold Rolls",
            cookingTime = "30 min",
            description = "A spicy Japanese-inspired roll with tuna, cucumber and chili mayonnaise.",
            imageUrl = "https://images.unsplash.com/photo-1579584425555-c3ce17fd4351?w=900",
            ingredients = listOf(
                "200 g sushi rice",
                "2 nori sheets",
                "120 g tuna suitable for raw consumption",
                "1/2 cucumber",
                "1/2 avocado",
                "2 tbsp mayonnaise",
                "1 tsp sriracha sauce",
                "1 tsp sesame seeds",
                "Soy sauce"
            ),
            instructions = listOf(
                "Rinse and cook the sushi rice.",
                "Season the rice with rice vinegar and let it cool.",
                "Keep the tuna refrigerated until preparation.",
                "Cut the tuna into small pieces.",
                "Mix mayonnaise with sriracha to prepare the spicy sauce.",
                "Combine the tuna with half of the spicy sauce.",
                "Place nori on a bamboo mat and spread rice over it.",
                "Add the tuna mixture, cucumber and avocado.",
                "Roll tightly and cut into 6–8 pieces.",
                "Drizzle with the remaining spicy sauce and serve immediately."
            )
        ),

        SushiRecipe(
            id = 4,
            name = "Salmon Avocado Roll",
            category = "Cold Rolls",
            cookingTime = "30 min",
            description = "A fresh and creamy combination of salmon, avocado and seasoned sushi rice.",
            imageUrl = "https://images.unsplash.com/photo-1617196034796-73dfa7b1fd56?w=900",
            ingredients = listOf(
                "200 g sushi rice",
                "2 nori sheets",
                "120 g fresh sushi-grade salmon",
                "1 ripe avocado",
                "1/2 cucumber",
                "2 tbsp rice vinegar",
                "1 tsp sugar",
                "Soy sauce"
            ),
            instructions = listOf(
                "Rinse the sushi rice and cook according to the package instructions.",
                "Season the warm rice with rice vinegar and sugar.",
                "Let the rice cool completely.",
                "Cut salmon, avocado and cucumber into long strips.",
                "Place a nori sheet on a bamboo mat.",
                "Spread a thin, even layer of rice over the nori.",
                "Place salmon, avocado and cucumber in the center.",
                "Roll tightly using the bamboo mat.",
                "Wet a sharp knife and cut the roll into equal pieces.",
                "Serve chilled with soy sauce."
            )
        ),

        // BAKED ROLLS

        SushiRecipe(
            id = 5,
            name = "Baked Philadelphia Roll",
            category = "Baked Rolls",
            cookingTime = "45 min",
            description = "A warm Philadelphia-style roll topped with creamy melted cheese.",
            imageUrl = "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=900",
            ingredients = listOf(
                "200 g sushi rice",
                "2 nori sheets",
                "100 g smoked salmon",
                "80 g cream cheese",
                "1/2 cucumber",
                "70 g mozzarella",
                "2 tbsp mayonnaise",
                "1 tbsp unagi sauce"
            ),
            instructions = listOf(
                "Rinse and cook the sushi rice.",
                "Season the rice with rice vinegar and let it cool.",
                "Cut salmon, cucumber and cream cheese into strips.",
                "Spread rice over a nori sheet.",
                "Add salmon, cream cheese and cucumber.",
                "Roll tightly and cut into 6–8 pieces.",
                "Arrange the pieces in an oven-safe dish.",
                "Mix grated mozzarella with mayonnaise.",
                "Place a small amount of the cheese mixture on each piece.",
                "Bake at 180°C for approximately 8–10 minutes until the topping melts.",
                "Drizzle with unagi sauce and serve warm."
            )
        ),

        SushiRecipe(
            id = 6,
            name = "Baked Salmon Roll",
            category = "Baked Rolls",
            cookingTime = "45 min",
            description = "A baked sushi roll with salmon, cucumber and a golden cheese topping.",
            imageUrl = "https://images.unsplash.com/photo-1553621042-f6e147245754?w=900",
            ingredients = listOf(
                "200 g sushi rice",
                "2 nori sheets",
                "120 g salmon",
                "1/2 cucumber",
                "60 g cream cheese",
                "70 g mozzarella",
                "2 tbsp mayonnaise",
                "Sesame seeds"
            ),
            instructions = listOf(
                "Rinse and cook the sushi rice.",
                "Season the rice with rice vinegar and allow it to cool.",
                "Cut salmon, cucumber and cream cheese into strips.",
                "Place nori on a bamboo mat and spread rice over it.",
                "Add salmon, cucumber and cream cheese.",
                "Roll tightly and cut into equal pieces.",
                "Mix grated mozzarella with mayonnaise.",
                "Place the cheese mixture on top of each roll.",
                "Arrange the pieces on a baking tray.",
                "Bake at 180°C for approximately 8–10 minutes until golden.",
                "Sprinkle with sesame seeds and serve warm."
            )
        ),

        SushiRecipe(
            id = 7,
            name = "Baked Crab Roll",
            category = "Baked Rolls",
            cookingTime = "40 min",
            description = "A creamy baked roll filled with crab sticks and cucumber.",
            imageUrl = "https://images.unsplash.com/photo-1579584425555-c3ce17fd4351?w=900",
            ingredients = listOf(
                "200 g sushi rice",
                "2 nori sheets",
                "100 g crab sticks",
                "1/2 cucumber",
                "60 g cream cheese",
                "60 g mozzarella",
                "2 tbsp mayonnaise",
                "1 spring onion"
            ),
            instructions = listOf(
                "Rinse and cook the sushi rice.",
                "Season the rice with rice vinegar and let it cool.",
                "Cut crab sticks and cucumber into thin strips.",
                "Spread rice evenly over a nori sheet.",
                "Add crab sticks, cucumber and cream cheese.",
                "Roll tightly and cut into pieces.",
                "Mix mozzarella with mayonnaise.",
                "Place the cheese topping over the rolls.",
                "Bake at 180°C for approximately 8–10 minutes.",
                "Garnish with chopped spring onion and serve warm."
            )
        ),

        SushiRecipe(
            id = 8,
            name = "Baked Shrimp Roll",
            category = "Baked Rolls",
            cookingTime = "45 min",
            description = "A delicious warm roll with shrimp, avocado and creamy cheese topping.",
            imageUrl = "https://images.unsplash.com/photo-1617196034796-73dfa7b1fd56?w=900",
            ingredients = listOf(
                "200 g sushi rice",
                "2 nori sheets",
                "120 g cooked shrimp",
                "1/2 avocado",
                "60 g cream cheese",
                "70 g mozzarella",
                "2 tbsp mayonnaise",
                "1 tbsp unagi sauce"
            ),
            instructions = listOf(
                "Rinse and cook the sushi rice.",
                "Season the rice with rice vinegar and let it cool.",
                "Cut the avocado into thin strips.",
                "Spread rice evenly over a nori sheet.",
                "Add cooked shrimp, avocado and cream cheese.",
                "Roll tightly and cut into equal pieces.",
                "Mix grated mozzarella with mayonnaise.",
                "Place the cheese topping on each roll.",
                "Arrange the pieces on a baking tray.",
                "Bake at 180°C for approximately 8–10 minutes until the topping melts.",
                "Drizzle with unagi sauce and serve warm."
            )
        ),

        // FRIED ROLLS

        SushiRecipe(
            id = 9,
            name = "Tempura Shrimp Roll",
            category = "Fried Rolls",
            cookingTime = "45 min",
            description = "A crunchy roll filled with crispy shrimp, avocado and cucumber.",
            imageUrl = "https://images.unsplash.com/photo-1553621042-f6e147245754?w=900",
            ingredients = listOf(
                "200 g sushi rice",
                "2 nori sheets",
                "120 g peeled shrimp",
                "1/2 cucumber",
                "1/2 avocado",
                "80 g tempura flour",
                "100 ml cold water",
                "Vegetable oil",
                "Soy sauce"
            ),
            instructions = listOf(
                "Rinse and cook the sushi rice.",
                "Season the rice with rice vinegar and let it cool.",
                "Mix tempura flour with cold water until just combined.",
                "Dip the shrimp into the tempura batter.",
                "Fry the shrimp in hot oil until golden and fully cooked.",
                "Place the cooked shrimp on paper towels to remove excess oil.",
                "Spread rice over a nori sheet.",
                "Add shrimp, cucumber and avocado.",
                "Roll tightly using a bamboo mat.",
                "Cut into pieces and serve with soy sauce."
            )
        ),

        SushiRecipe(
            id = 10,
            name = "Fried California Roll",
            category = "Fried Rolls",
            cookingTime = "45 min",
            description = "A crispy deep-fried version of the classic California roll.",
            imageUrl = "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=900",
            ingredients = listOf(
                "200 g sushi rice",
                "2 nori sheets",
                "100 g crab sticks",
                "1/2 avocado",
                "1/2 cucumber",
                "1 egg",
                "50 g all-purpose flour",
                "80 g panko breadcrumbs",
                "Vegetable oil"
            ),
            instructions = listOf(
                "Rinse and cook the sushi rice.",
                "Season the rice with rice vinegar and let it cool.",
                "Cut crab sticks, avocado and cucumber into strips.",
                "Spread rice over a nori sheet.",
                "Add crab sticks, avocado and cucumber.",
                "Roll tightly and press gently to keep its shape.",
                "Prepare three bowls with flour, beaten egg and panko breadcrumbs.",
                "Coat the entire roll in flour, then egg, then panko.",
                "Carefully fry in hot oil until golden and crispy.",
                "Drain on paper towels and let it cool slightly.",
                "Cut into pieces and serve with your favorite sushi sauce."
            )
        ),

        SushiRecipe(
            id = 11,
            name = "Crispy Salmon Roll",
            category = "Fried Rolls",
            cookingTime = "40 min",
            description = "A crunchy fried roll filled with cooked salmon and cream cheese.",
            imageUrl = "https://images.unsplash.com/photo-1579584425555-c3ce17fd4351?w=900",
            ingredients = listOf(
                "200 g sushi rice",
                "2 nori sheets",
                "120 g cooked salmon",
                "60 g cream cheese",
                "1/2 cucumber",
                "1 egg",
                "50 g all-purpose flour",
                "80 g panko breadcrumbs",
                "Vegetable oil"
            ),
            instructions = listOf(
                "Rinse and cook the sushi rice.",
                "Season the rice with rice vinegar and let it cool.",
                "Cook the salmon thoroughly and allow it to cool.",
                "Flake the salmon into small pieces.",
                "Spread rice evenly over a nori sheet.",
                "Add salmon, cream cheese and cucumber.",
                "Roll tightly into a cylinder.",
                "Prepare bowls with flour, beaten egg and panko breadcrumbs.",
                "Coat the entire roll in flour, egg and panko.",
                "Fry in hot oil until golden and crispy.",
                "Drain on paper towels, cut into pieces and serve warm."
            )
        ),

        SushiRecipe(
            id = 12,
            name = "Spicy Tempura Roll",
            category = "Fried Rolls",
            cookingTime = "45 min",
            description = "A crispy shrimp tempura roll finished with spicy mayonnaise.",
            imageUrl = "https://images.unsplash.com/photo-1617196034796-73dfa7b1fd56?w=900",
            ingredients = listOf(
                "200 g sushi rice",
                "2 nori sheets",
                "120 g peeled shrimp",
                "1/2 avocado",
                "1/2 cucumber",
                "80 g tempura flour",
                "100 ml cold water",
                "2 tbsp mayonnaise",
                "1 tsp sriracha sauce",
                "Vegetable oil"
            ),
            instructions = listOf(
                "Rinse and cook the sushi rice.",
                "Season the rice with rice vinegar and let it cool.",
                "Mix tempura flour with cold water until just combined.",
                "Dip shrimp in the batter and fry until golden and fully cooked.",
                "Place the cooked shrimp on paper towels.",
                "Spread rice evenly over a nori sheet.",
                "Add shrimp, avocado and cucumber.",
                "Roll tightly and cut into equal pieces.",
                "Mix mayonnaise with sriracha sauce.",
                "Drizzle the spicy mayonnaise over the rolls.",
                "Serve immediately while the shrimp is crispy."
            )
        )
    )
}
