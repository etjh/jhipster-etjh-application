import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_LOCAL_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './contact-moment.reducer';

export const ContactMomentDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const contactMomentEntity = useAppSelector(state => state.swinkedin.contactMoment.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="contactMomentDetailsHeading">
          <Translate contentKey="swinkedInApp.contactMoment.detail.title">ContactMoment</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{contactMomentEntity.id}</dd>
          <dt>
            <span id="moment">
              <Translate contentKey="swinkedInApp.contactMoment.moment">Moment</Translate>
            </span>
          </dt>
          <dd>
            {contactMomentEntity.moment ? (
              <TextFormat value={contactMomentEntity.moment} type="date" format={APP_LOCAL_DATE_FORMAT} />
            ) : null}
          </dd>
          <dt>
            <span id="description">
              <Translate contentKey="swinkedInApp.contactMoment.description">Description</Translate>
            </span>
          </dt>
          <dd>{contactMomentEntity.description}</dd>
          <dt>
            <Translate contentKey="swinkedInApp.contactMoment.swinkedInContact">Swinked In Contact</Translate>
          </dt>
          <dd>{contactMomentEntity.swinkedInContact ? contactMomentEntity.swinkedInContact.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/contact-moment" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/contact-moment/${contactMomentEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default ContactMomentDetail;
