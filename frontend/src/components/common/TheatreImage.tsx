import React, { useState } from 'react';

interface TheatreImageProps {
  src?: string | null;
  alt: string;
  className?: string;
}

const THEATRE_FALLBACK = '/images/theatres/multiplex.svg';

export const TheatreImage: React.FC<TheatreImageProps> = ({ src, alt, className = '' }) => {
  const [imgSrc, setImgSrc] = useState(src || THEATRE_FALLBACK);
  const [loaded, setLoaded] = useState(false);

  return (
    <div className="relative w-full h-full overflow-hidden bg-cinema-elevated">
      {!loaded && <div className="absolute inset-0 bg-cinema-elevated animate-pulse" />}
      <img
        src={imgSrc || THEATRE_FALLBACK}
        alt={alt}
        loading="lazy"
        onLoad={() => setLoaded(true)}
        onError={() => {
          setLoaded(true);
          if (imgSrc !== THEATRE_FALLBACK) {
            setImgSrc(THEATRE_FALLBACK);
          }
        }}
        className={`w-full h-full object-cover transition-opacity duration-300 ${
          loaded ? 'opacity-100' : 'opacity-0'
        } ${className}`}
      />
    </div>
  );
};
