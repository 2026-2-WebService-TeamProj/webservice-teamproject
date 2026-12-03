import React from 'react'
import { errorMessage } from '../api'
import { useDeleteArticleMutation } from '../hooks'

function DeleteArticleButton() {
  const { mutate, isLoading } = useDeleteArticleMutation()

  function onClick() {
    if (!window.confirm('이 후기를 삭제할까요? 삭제하면 되돌릴 수 없어요.')) return

    mutate(undefined, {
      onError: (error) => window.alert(errorMessage(error, '삭제하지 못했습니다.')),
    })
  }

  return (
    <button disabled={isLoading} onClick={onClick} type="button" className="btn btn-outline-danger btn-sm">
      <i className="ion-trash-a" /> 삭제
    </button>
  )
}

export default DeleteArticleButton
