package com.ecommerce.application.auth.entity;

import com.ecommerce.application.user.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_identities", uniqueConstraints = {
        @UniqueConstraint(
                name = "uq_user_identities_provider_subject",
                columnNames = {"provider", "provider_subject"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserIdentity   {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    @Column(name = "provider" , nullable = false, length = 30, updatable = false)
    private String provider;

    @Column(name = "provider_subject", nullable = false, length = 255, updatable = false)
    private String providerSubject;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public UserIdentity(User user, String provider, String providerSubject){
        this.user = user;
        this.provider = provider;
        this.providerSubject = providerSubject;
    }
}
