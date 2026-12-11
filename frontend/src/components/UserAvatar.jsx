import React from 'react'

function UserAvatar({ image, alt = '사용자 프로필', size = 32, className = '' }) {
  const [imageFailed, setImageFailed] = React.useState(false)
  const style = { width: size, height: size }

  React.useEffect(() => {
    setImageFailed(false)
  }, [image])

  if (image && !imageFailed) {
    return (
      <img
        src={image}
        alt={alt}
        className={`user-avatar ${className}`}
        style={style}
        onError={() => setImageFailed(true)}
      />
    )
  }

  return (
    <span className={`user-avatar user-avatar-placeholder ${className}`} style={style} role="img" aria-label={alt}>
      <i className="ion-person" aria-hidden="true" />
    </span>
  )
}

export default UserAvatar
