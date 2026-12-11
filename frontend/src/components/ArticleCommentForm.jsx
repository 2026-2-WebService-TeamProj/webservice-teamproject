import { Formik, Form, Field } from 'formik'
import React from 'react'
import { useAddCommentMutation, useArticleQuery } from '../hooks'
import UserAvatar from './UserAvatar'

function ArticleCommentForm() {
  const { data } = useArticleQuery()
  const { mutateAsync } = useAddCommentMutation()
  const { author } = data.article

  async function onSubmit({ body }, { resetForm }) {
    await mutateAsync({
      comment: {
        body,
      },
    })

    resetForm()
  }

  return (
    <Formik onSubmit={onSubmit} initialValues={{ body: '' }}>
      {({ isSubmitting }) => (
        <Form className="card comment-form">
          <div className="card-block">
            <Field
              name="body"
              as="textarea"
              required
              className="form-control"
              placeholder="댓글을 입력하세요..."
              rows={3}
            />
          </div>
          <div className="card-footer">
            <UserAvatar image={author?.image} className="comment-author-img" alt={`${author?.username || '사용자'} 프로필`} />
            <button disabled={isSubmitting} type="submit" className="btn btn-sm btn-primary">
              댓글 등록
            </button>
          </div>
        </Form>
      )}
    </Formik>
  )
}

export default ArticleCommentForm
