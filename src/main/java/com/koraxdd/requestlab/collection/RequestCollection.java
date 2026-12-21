package com.koraxdd.requestlab.collection;

import com.koraxdd.requestlab.user.User;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "collections")
public class RequestCollection {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String name;

    public RequestCollection(User user, String name) {
        this.user = user;
        this.name = name;
    }

    protected RequestCollection() {
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
