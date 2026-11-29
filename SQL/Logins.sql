use master
go

create login usr_completo with password='123'
go
alter login usr_completo with default_database=Envios
go

create login usr_limitado with password='123'
go
alter login usr_limitado with default_database=Envios
go

exec sp_helplogins usr_completo
exec sp_helplogins usr_limitado
go

use Envios
go

create user usr_completo
create user usr_limitado
go

exec sp_addrole RolCompleto
exec sp_addrole RolConsulta
go

exec sp_addrolemember RolCompleto, usr_completo
exec sp_addrolemember RolConsulta, usr_limitado
go

grant select, insert, update, delete on Clientes to RolCompleto
grant select, insert, update, delete on Tipos to RolCompleto
grant execute on Sp_MantCli to RolCompleto
go

grant select on Clientes to RolConsulta
grant select on Tipos to RolConsulta
go

exec sp_helpuser
go