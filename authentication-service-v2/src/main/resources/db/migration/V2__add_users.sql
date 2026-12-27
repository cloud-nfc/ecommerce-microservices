INSERT INTO users(username, password, enabled)
VALUES ('test', '{bcrypt}$2y$10$YqdZG/ma6vO7k6Kkg/gZJOPqJBDwI4Asz6iH25fgVW4LEnBoz.6xe', 1),
	   ('admin', '{bcrypt}$2y$10$aci1JgppoI4afbhq6/mPWuPNCH9gZtmPYU07IRra9z29NWOU.3kcm', 1);
	   
INSERT INTO authorities(username, authority)
VALUES ('test', 'ROLE_CUSTOMER'),
	   ('admin', 'ROLE_ADMIN');