package com.familyleague.league.entity;

import com.familyleague.audit.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "leagues")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class League extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @OneToMany(mappedBy = "league", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Season> seasons = new ArrayList<>();
}
