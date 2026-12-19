package nl.etjh.swinkedin.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A SwinkedInContact.
 */
@Entity
@Table(name = "swinked_in_contact")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SwinkedInContact implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "email")
    private String email;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "swinkedInContact")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "swinkedInContact" }, allowSetters = true)
    private Set<ContactMoment> contactMoments = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public SwinkedInContact id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public SwinkedInContact name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return this.email;
    }

    public SwinkedInContact email(String email) {
        this.setEmail(email);
        return this;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Set<ContactMoment> getContactMoments() {
        return this.contactMoments;
    }

    public void setContactMoments(Set<ContactMoment> contactMoments) {
        if (this.contactMoments != null) {
            this.contactMoments.forEach(i -> i.setSwinkedInContact(null));
        }
        if (contactMoments != null) {
            contactMoments.forEach(i -> i.setSwinkedInContact(this));
        }
        this.contactMoments = contactMoments;
    }

    public SwinkedInContact contactMoments(Set<ContactMoment> contactMoments) {
        this.setContactMoments(contactMoments);
        return this;
    }

    public SwinkedInContact addContactMoment(ContactMoment contactMoment) {
        this.contactMoments.add(contactMoment);
        contactMoment.setSwinkedInContact(this);
        return this;
    }

    public SwinkedInContact removeContactMoment(ContactMoment contactMoment) {
        this.contactMoments.remove(contactMoment);
        contactMoment.setSwinkedInContact(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SwinkedInContact)) {
            return false;
        }
        return getId() != null && getId().equals(((SwinkedInContact) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SwinkedInContact{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", email='" + getEmail() + "'" +
            "}";
    }
}
