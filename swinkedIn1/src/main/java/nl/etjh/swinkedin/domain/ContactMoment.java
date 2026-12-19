package nl.etjh.swinkedin.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A ContactMoment.
 */
@Entity
@Table(name = "contact_moment")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ContactMoment implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "moment")
    private LocalDate moment;

    @Column(name = "description")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "contactMoments" }, allowSetters = true)
    private SwinkedInContact swinkedInContact;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ContactMoment id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getMoment() {
        return this.moment;
    }

    public ContactMoment moment(LocalDate moment) {
        this.setMoment(moment);
        return this;
    }

    public void setMoment(LocalDate moment) {
        this.moment = moment;
    }

    public String getDescription() {
        return this.description;
    }

    public ContactMoment description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public SwinkedInContact getSwinkedInContact() {
        return this.swinkedInContact;
    }

    public void setSwinkedInContact(SwinkedInContact swinkedInContact) {
        this.swinkedInContact = swinkedInContact;
    }

    public ContactMoment swinkedInContact(SwinkedInContact swinkedInContact) {
        this.setSwinkedInContact(swinkedInContact);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ContactMoment)) {
            return false;
        }
        return getId() != null && getId().equals(((ContactMoment) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ContactMoment{" +
            "id=" + getId() +
            ", moment='" + getMoment() + "'" +
            ", description='" + getDescription() + "'" +
            "}";
    }
}
