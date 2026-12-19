package nl.etjh.swinkedin.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * A ContactMoment.
 */
@Table("contact_moment")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ContactMoment implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Column("id")
    private Long id;

    @Column("moment")
    private LocalDate moment;

    @Column("description")
    private String description;

    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "contactMoments" }, allowSetters = true)
    private SwinkedInContact swinkedInContact;

    @Column("swinked_in_contact_id")
    private Long swinkedInContactId;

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
        this.swinkedInContactId = swinkedInContact != null ? swinkedInContact.getId() : null;
    }

    public ContactMoment swinkedInContact(SwinkedInContact swinkedInContact) {
        this.setSwinkedInContact(swinkedInContact);
        return this;
    }

    public Long getSwinkedInContactId() {
        return this.swinkedInContactId;
    }

    public void setSwinkedInContactId(Long swinkedInContact) {
        this.swinkedInContactId = swinkedInContact;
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
