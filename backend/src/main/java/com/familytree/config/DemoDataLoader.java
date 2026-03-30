package com.familytree.config;

import com.familytree.domain.FamilyTree;
import com.familytree.domain.Gender;
import com.familytree.domain.Person;
import com.familytree.domain.Relationship;
import com.familytree.domain.RelationshipType;
import com.familytree.domain.User;
import com.familytree.repository.FamilyTreeRepository;
import com.familytree.repository.PersonRepository;
import com.familytree.repository.RelationshipRepository;
import com.familytree.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Configuration
@Profile("demo")
public class DemoDataLoader {

    @Bean
    CommandLineRunner loadDemo(
            UserRepository userRepository,
            FamilyTreeRepository familyTreeRepository,
            PersonRepository personRepository,
            RelationshipRepository relationshipRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (userRepository.existsByEmailIgnoreCase("demo@familytree.local")) {
                return;
            }
            User owner = userRepository.save(User.builder()
                    .email("demo@familytree.local")
                    .passwordHash(passwordEncoder.encode("demo-demo"))
                    .createdAt(Instant.now())
                    .build());

            FamilyTree tree = familyTreeRepository.save(FamilyTree.builder()
                    .name("Demo lineage")
                    .owner(owner)
                    .isPublic(true)
                    .createdAt(Instant.now())
                    .build());

            Person ann = personRepository.save(Person.builder()
                    .id(UUID.randomUUID())
                    .firstName("Ann")
                    .lastName("Dupont")
                    .usualName("Ann")
                    .birthDate(LocalDate.of(1960, 4, 12))
                    .gender(Gender.FEMALE)
                    .alive(true)
                    .birthPlace("Lyon, France")
                    .createdBy(owner)
                    .tree(tree)
                    .build());

            Person marc = personRepository.save(Person.builder()
                    .id(UUID.randomUUID())
                    .firstName("Marc")
                    .lastName("Dupont")
                    .birthDateApprox("ca. 1958")
                    .gender(Gender.MALE)
                    .alive(true)
                    .birthPlace("Paris, France")
                    .createdBy(owner)
                    .tree(tree)
                    .build());

            Person lea = personRepository.save(Person.builder()
                    .id(UUID.randomUUID())
                    .firstName("Léa")
                    .lastName("Dupont")
                    .birthDate(LocalDate.of(1990, 8, 1))
                    .gender(Gender.FEMALE)
                    .alive(true)
                    .createdBy(owner)
                    .tree(tree)
                    .build());

            Person tom = personRepository.save(Person.builder()
                    .id(UUID.randomUUID())
                    .firstName("Tom")
                    .lastName("Martin")
                    .birthDate(LocalDate.of(1992, 1, 20))
                    .gender(Gender.MALE)
                    .alive(true)
                    .createdBy(owner)
                    .tree(tree)
                    .build());

            relationshipRepository.save(Relationship.builder()
                    .type(RelationshipType.MARRIAGE)
                    .person1(ann)
                    .person2(marc)
                    .startDate(LocalDate.of(1985, 6, 1))
                    .active(true)
                    .build());

            relationshipRepository.save(Relationship.builder()
                    .type(RelationshipType.PARENT)
                    .person1(ann)
                    .person2(lea)
                    .active(true)
                    .build());

            relationshipRepository.save(Relationship.builder()
                    .type(RelationshipType.PARENT)
                    .person1(marc)
                    .person2(lea)
                    .active(true)
                    .build());

            relationshipRepository.save(Relationship.builder()
                    .type(RelationshipType.PARENT)
                    .person1(marc)
                    .person2(tom)
                    .active(true)
                    .build());
        };
    }
}
