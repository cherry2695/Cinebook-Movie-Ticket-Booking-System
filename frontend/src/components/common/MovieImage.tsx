import React, { useState } from 'react';

interface MovieImageProps {
  src?: string | null;
  alt: string;
  variant?: 'poster' | 'backdrop';
  className?: string;
}

const POSTER_FALLBACK = '/images/posters/vrushakarma.svg';
const BACKDROP_FALLBACK = '/images/banners/avengers-doomsday.svg';

export const MovieImage: React.FC<MovieImageProps> = ({
  src,
  alt,
  variant = 'poster',
  className = '',
}) => {
  const fallback = variant === 'backdrop' ? BACKDROP_FALLBACK : POSTER_FALLBACK;
  const [imgSrc, setImgSrc] = useState(src || fallback);
  const [loaded, setLoaded] = useState(false);

  return (
    <div className="relative w-full h-full overflow-hidden bg-cinema-elevated">
      {!loaded && (
        <div className="absolute inset-0 bg-gradient-to-br from-cinema-elevated via-cinema-surface to-cinema-elevated animate-pulse" />
      )}
      <img
        src={imgSrc || fallback}
        alt={alt}
        loading="lazy"
        onLoad={() => setLoaded(true)}
        onError={() => {
          setLoaded(true);
          if (imgSrc !== fallback) {
            setImgSrc(fallback);
          }
        }}
        className={`w-full h-full object-cover transition-opacity duration-300 ${
          loaded ? 'opacity-100' : 'opacity-0'
        } ${className}`}
      />
    </div>
  );
};
