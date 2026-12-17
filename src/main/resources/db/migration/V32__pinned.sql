-- «Doim birinchi» — kategoriyada har doim eng tepada turadigan mahsulot (narx va «Yangi»dan qat'i nazar)
ALTER TABLE product ADD COLUMN pinned boolean NOT NULL DEFAULT false;
UPDATE product SET pinned = true WHERE name = 'Klubnika boxs' AND NOT archived;
