import contactMoment from 'app/entities/contact-moment/contact-moment.reducer';
import domain from 'app/entities/domain/domain.reducer';
import expert from 'app/entities/expert/expert.reducer';
import swinkedInContact from 'app/entities/swinked-in-contact/swinked-in-contact.reducer';
/* jhipster-needle-add-reducer-import - JHipster will add reducer here */

const entitiesReducers = {
  swinkedInContact,
  contactMoment,
  expert,
  domain,
  // jhipster-needle-add-reducer-combine - JHipster will add reducer here
};

export default entitiesReducers;
