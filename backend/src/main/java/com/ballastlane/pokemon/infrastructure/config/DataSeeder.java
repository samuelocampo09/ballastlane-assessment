package com.ballastlane.pokemon.infrastructure.config;

import com.ballastlane.pokemon.domain.model.Pokemon;
import com.ballastlane.pokemon.domain.model.User;
import com.ballastlane.pokemon.domain.port.PasswordEncoderPort;
import com.ballastlane.pokemon.domain.port.PokemonRepositoryPort;
import com.ballastlane.pokemon.domain.port.UserRepositoryPort;
import com.ballastlane.pokemon.domain.model.PokemonStat;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    @Bean
    CommandLineRunner seedDemoData(
            UserRepositoryPort userRepository,
            PokemonRepositoryPort pokemonRepository,
            PasswordEncoderPort passwordEncoder
    ) {
        return args -> {
            if (!userRepository.existsByUsername("demo")) {
                User demo = new User(
                        "demo",
                        "demo@ballastlane.local",
                        passwordEncoder.encode("demo123"),
                        User.Role.ADMIN
                );
                userRepository.save(demo);
                log.info("Seeded demo user: demo / demo123");
            }

            if (pokemonRepository.findAllByOwner("demo").isEmpty()) {
                Pokemon bulbasaur = new Pokemon();
                bulbasaur.setOwnerUsername("demo");
                bulbasaur.setPokeApiId(1);
                bulbasaur.setName("bulbasaur");
                bulbasaur.setSpriteUrl("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/1.png");
                bulbasaur.setImageUrl("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/1.png");
                bulbasaur.setCategories(List.of("grass", "poison"));
                bulbasaur.setMass(6.9);
                bulbasaur.setSkills(List.of("overgrow", "chlorophyll"));
                bulbasaur.setStats(List.of(
                        new PokemonStat("hp", 45),
                        new PokemonStat("attack", 49),
                        new PokemonStat("defense", 49),
                        new PokemonStat("special-attack", 65),
                        new PokemonStat("special-defense", 65),
                        new PokemonStat("speed", 45)
                ));
                bulbasaur.setDescription("A strange seed was planted on its back at birth. The plant sprouts and grows with this Pokemon.");
                bulbasaur.setEvolutionLine(List.of("bulbasaur", "ivysaur", "venusaur"));
                bulbasaur.setLocalizedName("Bulbasaur");
                bulbasaur.setRegion("Kanto");
                bulbasaur.setInternalTag("starter");

                Pokemon pikachu = new Pokemon();
                pikachu.setOwnerUsername("demo");
                pikachu.setPokeApiId(25);
                pikachu.setName("pikachu");
                pikachu.setSpriteUrl("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/25.png");
                pikachu.setImageUrl("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/25.png");
                pikachu.setCategories(List.of("electric"));
                pikachu.setMass(6.0);
                pikachu.setSkills(List.of("static", "lightning-rod"));
                pikachu.setStats(List.of(
                        new PokemonStat("hp", 35),
                        new PokemonStat("attack", 55),
                        new PokemonStat("defense", 40),
                        new PokemonStat("special-attack", 50),
                        new PokemonStat("special-defense", 50),
                        new PokemonStat("speed", 90)
                ));
                pikachu.setDescription("When several of these Pokemon gather, their electricity can cause lightning storms.");
                pikachu.setEvolutionLine(List.of("pichu", "pikachu", "raichu"));
                pikachu.setLocalizedName("Pikachu");
                pikachu.setRegion("Kanto");
                pikachu.setInternalTag("mascot");

                pokemonRepository.save(bulbasaur);
                pokemonRepository.save(pikachu);
                log.info("Seeded local Pokemon demo records for user demo");
            }
        };
    }
}
