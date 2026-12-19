import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getSwinkedInContacts } from 'app/entities/swinked-in-contact/swinked-in-contact.reducer';

import { createEntity, getEntity, reset, updateEntity } from './contact-moment.reducer';

export const ContactMomentUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const swinkedInContacts = useAppSelector(state => state.swinkedin.swinkedInContact.entities);
  const contactMomentEntity = useAppSelector(state => state.swinkedin.contactMoment.entity);
  const loading = useAppSelector(state => state.swinkedin.contactMoment.loading);
  const updating = useAppSelector(state => state.swinkedin.contactMoment.updating);
  const updateSuccess = useAppSelector(state => state.swinkedin.contactMoment.updateSuccess);

  const handleClose = () => {
    navigate('/contact-moment');
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getSwinkedInContacts({}));
  }, []);

  useEffect(() => {
    if (updateSuccess) {
      handleClose();
    }
  }, [updateSuccess]);

  const saveEntity = values => {
    if (values.id !== undefined && typeof values.id !== 'number') {
      values.id = Number(values.id);
    }

    const entity = {
      ...contactMomentEntity,
      ...values,
      swinkedInContact: swinkedInContacts.find(it => it.id.toString() === values.swinkedInContact?.toString()),
    };

    if (isNew) {
      dispatch(createEntity(entity));
    } else {
      dispatch(updateEntity(entity));
    }
  };

  const defaultValues = () =>
    isNew
      ? {}
      : {
          ...contactMomentEntity,
          swinkedInContact: contactMomentEntity?.swinkedInContact?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="swinkedInApp.contactMoment.home.createOrEditLabel" data-cy="ContactMomentCreateUpdateHeading">
            <Translate contentKey="swinkedInApp.contactMoment.home.createOrEditLabel">Create or edit a ContactMoment</Translate>
          </h2>
        </Col>
      </Row>
      <Row className="justify-content-center">
        <Col md="8">
          {loading ? (
            <p>Loading...</p>
          ) : (
            <ValidatedForm mode="all" defaultValues={defaultValues()} onSubmit={saveEntity}>
              {!isNew && (
                <ValidatedField
                  name="id"
                  required
                  readOnly
                  id="contact-moment-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('swinkedInApp.contactMoment.moment')}
                id="contact-moment-moment"
                name="moment"
                data-cy="moment"
                type="date"
              />
              <ValidatedField
                label={translate('swinkedInApp.contactMoment.description')}
                id="contact-moment-description"
                name="description"
                data-cy="description"
                type="text"
              />
              <ValidatedField
                id="contact-moment-swinkedInContact"
                name="swinkedInContact"
                data-cy="swinkedInContact"
                label={translate('swinkedInApp.contactMoment.swinkedInContact')}
                type="select"
              >
                <option value="" key="0" />
                {swinkedInContacts
                  ? swinkedInContacts.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/contact-moment" replace variant="info">
                <FontAwesomeIcon icon="arrow-left" />
                &nbsp;
                <span className="d-none d-md-inline">
                  <Translate contentKey="entity.action.back">Back</Translate>
                </span>
              </Button>
              &nbsp;
              <Button variant="primary" id="save-entity" data-cy="entityCreateSaveButton" type="submit" disabled={updating}>
                <FontAwesomeIcon icon="save" />
                &nbsp;
                <Translate contentKey="entity.action.save">Save</Translate>
              </Button>
            </ValidatedForm>
          )}
        </Col>
      </Row>
    </div>
  );
};

export default ContactMomentUpdate;
